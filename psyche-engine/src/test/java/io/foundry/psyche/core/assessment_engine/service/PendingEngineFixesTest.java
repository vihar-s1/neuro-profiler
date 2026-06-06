package io.foundry.psyche.core.assessment_engine.service;

import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationRequest;
import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationResult;
import io.foundry.psyche.core.scoring.engine.ConfigurableScoringEngine;
import io.foundry.psyche.core.scoring.service.ScoringService;
import io.foundry.psyche.domain.answer_option.model.AnswerOption;
import io.foundry.psyche.domain.answer_option.service.AnswerOptionService;
import io.foundry.psyche.domain.assessment.model.Assessment;
import io.foundry.psyche.domain.assessment.service.AssessmentService;
import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.assessment_result.service.AssessmentResultService;
import io.foundry.psyche.domain.response.model.Response;
import io.foundry.psyche.domain.response.service.ResponseService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Engine-level tests for behaviors the Day-1/2 plan introduces or hardens.
 * Bar for inclusion: catching the assertion firing must save a clinician
 * or participant from a real bad outcome — wrong diagnosis, lost work, lost
 * audit trail, exploitable race.
 *
 *  | Task | Test                                       | Real-world fault prevented                       |
 *  |------|--------------------------------------------|--------------------------------------------------|
 *  | #8   | unknownAssessmentTypeMustFail              | Unknown assessment type silently scored as ADHD  |
 *  | #10  | evaluateMustReuseResultFromStart           | Two AssessmentResult rows per session → audit mess|
 *  | #11  | timeLimitJustExceededFails                  | Late submissions count as valid                  |
 *  | #11  | timeLimitJustUnderPasses                    | Off-by-one rejects on-time submissions           |
 *  | #11  | nullTimeLimitMeansNoLimit                   | Untimed assessments wrongly time out             |
 *  | #12  | unknownQuestionIdRejected                   | Garbage responses persisted with valid score=0   |
 *  | #12  | duplicateQuestionIdInResponseRejected       | Same question double-counted (no DB unique key)  |
 *  |  —   | concurrentEvaluateMustNotDoubleCreate        | Race condition → two persisted results           |
 *  |  —   | emptyAssessmentRejected                     | Brand-new assessment with 0 questions = MINIMAL  |
 *  | NEW  | startIsIdempotentForInProgressSession       | Double-click / retry creates orphaned IN_PROGRESS rows |
 *  | NEW  | startAfterCompletionCreatesNewSession        | Naive idempotency dedup would block re-attempts  |
 *  | NEW  | startRejectsInactiveAssessment              | Participant can begin a deactivated assessment   |
 */
class PendingEngineFixesTest {

	private static final String ASSESSMENT_ID = "adhd-assessment";

	private StubAssessmentService assessmentService;
	private StubAssessmentResultService resultService;
	private StubResponseService responseService;
	private StubAnswerOptionService answerOptionService;
	private ScoringService scoringService;
	private AssessmentEngine engine;

	@BeforeEach
	void setUp() {
		assessmentService = new StubAssessmentService();
		resultService = new StubAssessmentResultService();
		responseService = new StubResponseService();
		answerOptionService = new StubAnswerOptionService();
		scoringService = new ScoringService(new ConfigurableScoringEngine());

		Assessment a = new Assessment();
		a.setId(ASSESSMENT_ID);
		a.setName("ADHD");
		a.setType("ADHD");
		a.setMaxScore(72);
		a.setActive(true);
		assessmentService.put(a);

		seedOption("opt-0", 0);
		seedOption("opt-1", 1);
		seedOption("opt-2", 2);

		engine = new AssessmentEngine(
			assessmentService, resultService, responseService,
			scoringService, answerOptionService
		);
	}

	// ── Task #8: unknown assessment type must not silently default ───────────

	@Test
	void unknownAssessmentTypeMustFail() {
		Assessment weird = new Assessment();
		weird.setId("weird-1");
		weird.setName("Custom");
		weird.setType("MADE_UP_TYPE_NOT_IN_SWITCH");
		weird.setMaxScore(100);
		weird.setActive(true);
		assessmentService.put(weird);

		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			"weird-1", "Alice", "alice@x.com",
			List.of(response("q0", "opt-2")),
			Instant.now(), null
		));

		assertFalse(result.isCompleted(),
			"unknown assessment type must surface as a failure result, " +
			"not be silently scored as ADHD");
		assertTrue(result.getMessage() != null
				&& (result.getMessage().toLowerCase().contains("type")
					|| result.getMessage().toLowerCase().contains("unsupported")),
			"failure message must name the unsupported type; got: " + result.getMessage());
	}

	// ── Task #10: evaluate must reuse the result row created by /start ───────

	@Test
	void evaluateMustReuseResultFromStart() {
		// Today: /start creates result row #1; /evaluate creates row #2.
		// Audit trail becomes two rows per session, and timeLimit can
		// never be enforced because /evaluate stores the wrong startTime.
		AssessmentResult started = engine.startAssessment(ASSESSMENT_ID, "Alice", "alice@x.com");
		Instant startedTime = started.getStartTime();
		String startedId = started.getId();

		engine.evaluate(new AssessmentEvaluationRequest(
			ASSESSMENT_ID, "Alice", "alice@x.com",
			List.of(response("q0", "opt-1")),
			Instant.now(), null
		));

		assertEquals(1, resultService.createCount(),
			"evaluate must update the existing in-progress result, not create a second row");
		AssessmentResult persisted = resultService.findById(startedId);
		assertNotNull(persisted, "the original result row must still exist by id");
		assertEquals(startedTime, persisted.getStartTime(),
			"startTime from /start must survive /evaluate — otherwise time-limit enforcement is meaningless");
		assertEquals("COMPLETED", persisted.getStatus(),
			"after evaluate, result status must transition IN_PROGRESS → COMPLETED");
	}

	// ── Task #11: time limit boundary cases (off-by-one) ─────────────────────

	@Test
	void timeLimitJustExceededFails() {
		setupTimedAssessment("timed-over", 60);
		seedStartedResult("timed-over", "alice@x.com",
			Instant.now().minusSeconds(61)); // 1 second OVER limit

		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			"timed-over", "Alice", "alice@x.com",
			List.of(response("q0", "opt-1")),
			Instant.now(), null
		));
		assertFalse(result.isCompleted(),
			"elapsed = limit+1 → must reject (otherwise late submissions count as valid)");
	}

	@Test
	void timeLimitJustUnderPasses() {
		setupTimedAssessment("timed-under", 60);
		seedStartedResult("timed-under", "bob@x.com",
			Instant.now().minusSeconds(30)); // well within limit

		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			"timed-under", "Bob", "bob@x.com",
			List.of(response("q0", "opt-1")),
			Instant.now(), null
		));
		assertTrue(result.isCompleted(),
			"elapsed < limit → must accept (off-by-one would reject on-time submissions)");
	}

	@Test
	void nullTimeLimitMeansNoLimit() {
		// timeLimitSeconds=null should mean "untimed assessment". An
		// over-zealous fix that compared elapsed > 0 against null would
		// reject every submission to an untimed assessment.
		setupTimedAssessment("untimed", null);
		seedStartedResult("untimed", "carol@x.com",
			Instant.now().minusSeconds(86_400)); // started a day ago

		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			"untimed", "Carol", "carol@x.com",
			List.of(response("q0", "opt-1")),
			Instant.now(), null
		));
		assertTrue(result.isCompleted(),
			"null timeLimitSeconds = untimed; submission must always succeed regardless of elapsed");
	}

	// ── Task #12: questionId membership ──────────────────────────────────────

	@Test
	void unknownQuestionIdRejected() {
		// Today: the engine accepts any questionId and persists the
		// response. After fix: the engine validates each response's
		// questionId is in the assessment's question set.
		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			ASSESSMENT_ID, "Alice", "alice@x.com",
			List.of(response("not-a-real-question-id", "opt-1")),
			Instant.now(), null
		));
		assertFalse(result.isCompleted(),
			"response with a questionId not belonging to the assessment must be rejected");
	}

	@Test
	void duplicateQuestionIdInResponseRejected() {
		// Found during the deep test review: the DB has no unique
		// constraint on (result_id, question_id), and the engine doesn't
		// dedup. A buggy client that sends the same questionId twice
		// gets that question's score DOUBLED in the total — silently.
		// This belongs in task #12 (questionId validation) but is a
		// distinct concern from "unknown questionId."
		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			ASSESSMENT_ID, "Alice", "alice@x.com",
			List.of(
				response("q0", "opt-2"),
				response("q0", "opt-2")  // same questionId twice
			),
			Instant.now(), null
		));
		assertFalse(result.isCompleted(),
			"duplicate questionId in responses must be rejected — " +
			"otherwise the same question's score gets double-counted");
	}

	// ── Concurrency: two simultaneous evaluates must not double-persist ──────

	@Test
	void concurrentEvaluateMustNotDoubleCreate() throws Exception {
		// Simulates the realistic browser/network race: the participant
		// double-clicks "submit" or a flaky network triggers two POSTs.
		// We must end up with exactly one persisted result. A naive impl
		// (no idempotency, no SELECT-FOR-UPDATE) creates two — silent
		// audit corruption and double-charging the scoring pipeline.
		AssessmentResult started = engine.startAssessment(ASSESSMENT_ID, "Race", "race@x.com");
		final String resultId = started.getId();

		ExecutorService pool = Executors.newFixedThreadPool(2);
		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch go = new CountDownLatch(1);

		Runnable task = () -> {
			ready.countDown();
			try { go.await(); } catch (InterruptedException ignored) {}
			engine.evaluate(new AssessmentEvaluationRequest(
				ASSESSMENT_ID, "Race", "race@x.com",
				List.of(response("q0", "opt-1")),
				Instant.now(), null
			));
		};

		pool.submit(task);
		pool.submit(task);
		ready.await(2, TimeUnit.SECONDS);
		go.countDown();
		pool.shutdown();
		assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS),
			"concurrent evaluates must complete within 5s");

		// After the fix to reuse-result-from-start, both threads should
		// target the same row. Total create count: 1 (the original /start).
		assertEquals(1, resultService.createCount(),
			"two concurrent /evaluate calls must not produce two persisted results");
	}

	// ── /start idempotency and active-assessment guard ──────────────────────

	@Test
	void startIsIdempotentForInProgressSession() {
		// Real-world triggers:
		//   - Participant double-clicks "Start"
		//   - Browser back-button + Resume sends a second POST
		//   - Mobile app loses signal mid-request and retries
		//   - Multiple tabs open the same assessment
		// Today: every /start writes a new IN_PROGRESS row regardless of
		// existing state. Clinician dashboards then show N orphaned
		// "starts" per session — and after task #10 lands, time-limit
		// enforcement uses the LATEST startTime, so a retry resets the
		// participant's clock for free.
		AssessmentResult first = engine.startAssessment(ASSESSMENT_ID, "Alice", "alice@x.com");
		assertEquals("IN_PROGRESS", first.getStatus(), "precondition: /start yields IN_PROGRESS");
		String firstId = first.getId();
		Instant firstStart = first.getStartTime();

		// Caller retries — same participant + assessment, no /evaluate in between.
		AssessmentResult second = engine.startAssessment(ASSESSMENT_ID, "Alice", "alice@x.com");

		assertEquals(firstId, second.getId(),
			"second /start must return the existing IN_PROGRESS result, not a new row");
		assertEquals(firstStart, second.getStartTime(),
			"startTime must come from the first /start — otherwise retries reset the time-limit clock");
		assertEquals(1, resultService.createCount(),
			"exactly one row must be persisted across two idempotent /start calls");
	}

	@Test
	void startAfterCompletionCreatesNewSession() {
		// Idempotency only applies WHILE a session is IN_PROGRESS. A
		// participant must be able to retake an assessment as a
		// follow-up after completing it. A naive dedup that matches on
		// (email, assessmentId) without filtering on status would block
		// every legitimate re-attempt.
		AssessmentResult first = engine.startAssessment(ASSESSMENT_ID, "Bob", "bob@x.com");
		// Drive it to COMPLETED via the real flow.
		engine.evaluate(new AssessmentEvaluationRequest(
			ASSESSMENT_ID, "Bob", "bob@x.com",
			List.of(response("q0", "opt-1")),
			Instant.now(), null
		));

		AssessmentResult second = engine.startAssessment(ASSESSMENT_ID, "Bob", "bob@x.com");

		assertNotEquals(first.getId(), second.getId(),
			"a fresh /start after a COMPLETED session must create a new row — " +
			"otherwise re-attempts are impossible");
		assertEquals("IN_PROGRESS", second.getStatus(),
			"the new row is a fresh in-progress session");
	}

	@Test
	void startRejectsInactiveAssessment() {
		// Found during the engine audit: startAssessment checks for
		// existence but NOT for isActive(). /evaluate has the active
		// check, but a participant can still begin a deactivated
		// assessment and only discover it at submission time —
		// after answering 50 questions for nothing.
		Assessment inactive = new Assessment();
		inactive.setId("inactive-asmt");
		inactive.setName("Retired");
		inactive.setType("ADHD");
		inactive.setMaxScore(72);
		inactive.setActive(false);
		assessmentService.put(inactive);

		// We expect either a clean exception or a failure-result equivalent.
		// We assert on outcome: no IN_PROGRESS row exists for this assessment.
		try {
			engine.startAssessment("inactive-asmt", "Dan", "dan@x.com");
		} catch (RuntimeException expected) {
			// Acceptable: the engine surfaces this with an exception
		}
		long persistedForInactive = resultService.created.stream()
			.filter(r -> "inactive-asmt".equals(r.getAssessmentId()))
			.count();
		assertEquals(0, persistedForInactive,
			"no AssessmentResult must be persisted for an inactive assessment");
	}

	// ── Engine guard: assessment with zero questions ─────────────────────────

	@Test
	void emptyAssessmentRejected() {
		// A brand-new assessment with no questions yet should not be
		// evaluable. Today: scoring engine computes 0/MINIMAL silently
		// and persists a result — clinician sees a "result" for an empty
		// quiz. After guard: failure result.
		Assessment empty = new Assessment();
		empty.setId("empty-assessment");
		empty.setName("Empty");
		empty.setType("ADHD");
		empty.setMaxScore(72);
		empty.setActive(true);
		assessmentService.put(empty);

		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			"empty-assessment", "Alice", "alice@x.com",
			List.of(response("phantom-q", "opt-1")), // unknown question id
			Instant.now(), null
		));
		assertFalse(result.isCompleted(),
			"evaluate on an assessment with no questions must not return a clinical result");
	}

	// ── Helpers ──────────────────────────────────────────────────────────────

	private void seedOption(String id, int weight) {
		AnswerOption o = new AnswerOption();
		o.setId(id);
		o.setText("opt " + weight);
		o.setOrder(weight);
		o.setScoreWeight(weight);
		answerOptionService.put(o);
	}

	private void setupTimedAssessment(String id, Integer timeLimitSeconds) {
		Assessment a = new Assessment();
		a.setId(id);
		a.setName("Timed-" + id);
		a.setType("ADHD");
		a.setMaxScore(72);
		a.setActive(true);
		a.setTimeLimitSeconds(timeLimitSeconds);
		assessmentService.put(a);
	}

	private void seedStartedResult(String assessmentId, String email, Instant startedAt) {
		AssessmentResult r = new AssessmentResult();
		r.setId(UUID.randomUUID().toString());
		r.setAssessmentId(assessmentId);
		r.setParticipantEmail(email);
		r.setStartTime(startedAt);
		r.setStatus("IN_PROGRESS");
		resultService.put(r);
	}

	private Response response(String questionId, String selectedOptionId) {
		Response r = new Response();
		r.setQuestionId(questionId);
		r.setSelectedOptionId(selectedOptionId);
		// Note: we no longer inject scores here. hydrateScores is covered
		// thoroughly in AssessmentEngineScoreInjectionTest.
		return r;
	}

	// ── Thread-safe stubs ────────────────────────────────────────────────────

	static class StubAssessmentService extends AssessmentService {
		final Map<String, Assessment> store = new ConcurrentHashMap<>();
		void put(Assessment a) { store.put(a.getId(), a); }
		@Override public Assessment findById(String id) { return store.get(id); }
	}

	static class StubAnswerOptionService extends AnswerOptionService {
		final Map<String, AnswerOption> store = new ConcurrentHashMap<>();
		void put(AnswerOption o) { store.put(o.getId(), o); }
		@Override public AnswerOption findById(String id) { return store.get(id); }
	}

	static class StubAssessmentResultService extends AssessmentResultService {
		final List<AssessmentResult> created = new ArrayList<>();
		final Map<String, AssessmentResult> store = new ConcurrentHashMap<>();

		void put(AssessmentResult r) { store.put(r.getId(), r); }
		int createCount() { synchronized (created) { return created.size(); } }

		@Override public AssessmentResult findById(String id) { return store.get(id); }

		@Override
		public AssessmentResult create(AssessmentResult r) {
			if (r.getId() == null) r.setId(UUID.randomUUID().toString());
			synchronized (created) { created.add(r); }
			store.put(r.getId(), r);
			return r;
		}

		@Override
		public AssessmentResult update(String id, AssessmentResult r) {
			r.setId(id);
			store.put(id, r);
			return r;
		}

		// The idempotency fix can use any of these to detect an existing
		// in-progress row; stub all three so we don't constrain the impl.

		@Override
		public List<AssessmentResult> findInProgress() {
			return store.values().stream()
				.filter(r -> "IN_PROGRESS".equals(r.getStatus()))
				.toList();
		}

		@Override
		public List<AssessmentResult> findByParticipantEmail(String email) {
			return store.values().stream()
				.filter(r -> email != null && email.equals(r.getParticipantEmail()))
				.toList();
		}

		@Override
		public List<AssessmentResult> findByAssessmentId(String assessmentId) {
			return store.values().stream()
				.filter(r -> assessmentId != null && assessmentId.equals(r.getAssessmentId()))
				.toList();
		}
	}

	static class StubResponseService extends ResponseService {
		final List<Response> saved = new ArrayList<>();
		@Override
		public Response create(Response r) {
			if (r.getId() == null) r.setId(UUID.randomUUID().toString());
			synchronized (saved) { saved.add(r); }
			return r;
		}
	}
}
