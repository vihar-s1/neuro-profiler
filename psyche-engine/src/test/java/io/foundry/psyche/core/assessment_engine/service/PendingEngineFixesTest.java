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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RED scaffold for engine-layer correctness fixes.
 *
 *  Task # | Test                                       | What goes green
 *  -------|--------------------------------------------|----------------------------------------------
 *   #8    | unknownAssessmentTypeShouldFail            | getScoringEngineType throws on unknown
 *   #10   | evaluateShouldReuseResultCreatedByStart    | evaluate loads result by resultId, no second create
 *   #11   | timeLimitExceededShouldFail                | evaluate compares elapsed vs assessment.timeLimitSeconds
 *
 * Tests not yet written here (intentionally — they need API surface that
 * doesn't exist on AssessmentEngine yet):
 *   - #12 questionId-membership validation  (needs QuestionService injected)
 *   - #11 passingScore pass/fail            (needs `passed` field on result)
 * Add those tests inline when those tasks start tomorrow.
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

	// ── Task #8: getScoringEngineType throws on unknown type ──────────────────

	@Test
	void unknownAssessmentTypeShouldFail() {
		// Today: getScoringEngineType has a `default: return "ADHD_ASRS"`
		// branch that silently mis-scores any unknown assessment type as
		// ADHD. After fix: it throws IllegalArgumentException, caught by
		// evaluate's broad catch (which #4 will make logged) and returned
		// as a failure result.
		Assessment weird = new Assessment();
		weird.setId("weird-1");
		weird.setName("Custom");
		weird.setType("MADE_UP_TYPE_NOT_IN_SWITCH");
		weird.setMaxScore(100);
		weird.setActive(true);
		assessmentService.put(weird);

		AssessmentEvaluationRequest req = new AssessmentEvaluationRequest(
			"weird-1", "Alice", "alice@x.com",
			List.of(response("q0", "opt-2", 0)),
			Instant.now(), null
		);

		AssessmentEvaluationResult result = engine.evaluate(req);

		assertFalse(result.isCompleted(),
			"unknown assessment type must not silently score as ADHD; " +
			"evaluate should return a failure result");
		assertTrue(
			result.getMessage() != null &&
				(result.getMessage().toLowerCase().contains("type")
					|| result.getMessage().toLowerCase().contains("unsupported")),
			"failure message should mention the unsupported type; got: " + result.getMessage()
		);
	}

	// ── Task #10: startTime workflow ──────────────────────────────────────────

	@Test
	void evaluateShouldReuseResultCreatedByStart() {
		// Workflow today:
		//   1. /start  → creates AssessmentResult #1 with startTime=T1
		//   2. /evaluate → creates AssessmentResult #2 with startTime=T2 (Instant.now())
		// Two result rows for one session. Time-limit enforcement is
		// impossible because the persisted start time is the second one,
		// not the user's actual start.
		//
		// After fix: /evaluate takes a resultId, loads result #1, and
		// updates it in place. Only one row exists; startTime is T1.
		AssessmentResult started = engine.startAssessment(ASSESSMENT_ID, "Alice", "alice@x.com");
		Instant T1 = started.getStartTime();
		assertNotNull(T1, "precondition: startAssessment sets startTime");

		// Sleep a tick so T2 would differ if evaluate creates a new row
		try { Thread.sleep(10); } catch (InterruptedException ignored) {}

		engine.evaluate(new AssessmentEvaluationRequest(
			ASSESSMENT_ID, "Alice", "alice@x.com",
			List.of(response("q0", "opt-1", 0)),
			Instant.now(), null
		));

		assertEquals(1, resultService.created.size(),
			"evaluate must reuse the result created by start, not create a second row");
		assertEquals(T1, resultService.created.get(0).getStartTime(),
			"original startTime must survive evaluate — time-limit enforcement depends on this");
	}

	// ── Task #11: time-limit enforcement ──────────────────────────────────────

	@Test
	void timeLimitExceededShouldFail() {
		// Assessment with a 60s time limit. Start was 10 minutes ago.
		// Today: timeLimitSeconds is read from DB but never compared
		// against the elapsed time, so evaluate succeeds.
		// After fix: evaluate returns a failure with "time limit" in the msg.
		Assessment timed = new Assessment();
		timed.setId("timed");
		timed.setName("ADHD-Timed");
		timed.setType("ADHD");
		timed.setMaxScore(72);
		timed.setActive(true);
		timed.setTimeLimitSeconds(60);
		assessmentService.put(timed);

		// Simulate: /start happened 10 minutes ago
		AssessmentResult started = new AssessmentResult();
		started.setId("started-result");
		started.setAssessmentId("timed");
		started.setParticipantEmail("alice@x.com");
		started.setStartTime(Instant.now().minusSeconds(600));
		started.setStatus("IN_PROGRESS");
		resultService.put(started);

		AssessmentEvaluationResult result = engine.evaluate(new AssessmentEvaluationRequest(
			"timed", "Alice", "alice@x.com",
			List.of(response("q0", "opt-1", 0)),
			Instant.now(), null
		));

		assertFalse(result.isCompleted(),
			"evaluate must reject when elapsed > timeLimitSeconds");
		assertTrue(
			result.getMessage() != null && result.getMessage().toLowerCase().contains("time"),
			"failure message should mention the time limit; got: " + result.getMessage()
		);
	}

	// ── Helpers (mirror AssessmentEngineScoreInjectionTest's stubs) ───────────

	private void seedOption(String id, int weight) {
		AnswerOption o = new AnswerOption();
		o.setId(id);
		o.setText("opt " + weight);
		o.setOrder(weight);
		o.setScoreWeight(weight);
		answerOptionService.put(o);
	}

	private Response response(String questionId, String selectedOptionId, int injectedScore) {
		Response r = new Response();
		r.setQuestionId(questionId);
		r.setSelectedOptionId(selectedOptionId);
		r.setScore(injectedScore);
		return r;
	}

	// ── Stubs ─────────────────────────────────────────────────────────────────

	static class StubAssessmentService extends AssessmentService {
		final Map<String, Assessment> store = new HashMap<>();
		void put(Assessment a) { store.put(a.getId(), a); }
		@Override public Assessment findById(String id) { return store.get(id); }
	}

	static class StubAnswerOptionService extends AnswerOptionService {
		final Map<String, AnswerOption> store = new HashMap<>();
		void put(AnswerOption o) { store.put(o.getId(), o); }
		@Override public AnswerOption findById(String id) { return store.get(id); }
	}

	static class StubAssessmentResultService extends AssessmentResultService {
		final List<AssessmentResult> created = new ArrayList<>();
		final Map<String, AssessmentResult> store = new HashMap<>();

		void put(AssessmentResult r) { store.put(r.getId(), r); }

		@Override public AssessmentResult findById(String id) { return store.get(id); }

		@Override
		public AssessmentResult create(AssessmentResult r) {
			if (r.getId() == null) r.setId(UUID.randomUUID().toString());
			created.add(r);
			store.put(r.getId(), r);
			return r;
		}

		@Override
		public AssessmentResult update(String id, AssessmentResult r) {
			r.setId(id);
			store.put(id, r);
			return r;
		}
	}

	static class StubResponseService extends ResponseService {
		final List<Response> saved = new ArrayList<>();
		@Override
		public Response create(Response r) {
			if (r.getId() == null) r.setId(UUID.randomUUID().toString());
			saved.add(r);
			return r;
		}
	}
}
