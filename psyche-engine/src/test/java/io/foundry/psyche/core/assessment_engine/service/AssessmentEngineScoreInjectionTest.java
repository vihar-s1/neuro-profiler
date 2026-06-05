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
 * Integration test for the score-injection vulnerability fix (P0-3).
 *
 * Before the fix, AssessmentEngine.evaluate() trusted the `score` field on each
 * client-submitted Response, letting an attacker submit `{ score: 999 }` and
 * have it counted toward the total. The fix (`hydrateScores`) re-derives every
 * response's score from the persisted AnswerOption.scoreWeight, ignoring the
 * client payload.
 *
 * These tests wire AssessmentEngine to in-memory stub services and confirm that
 * injected scores never reach the scoring engine — the totals always match what
 * the server-side weights say they should be.
 */
class AssessmentEngineScoreInjectionTest {

	private StubAssessmentService assessmentService;
	private StubAssessmentResultService resultService;
	private StubResponseService responseService;
	private StubAnswerOptionService answerOptionService;
	private ScoringService scoringService;
	private AssessmentEngine engine;

	private static final String ASSESSMENT_ID = "adhd-assessment";

	@BeforeEach
	void setUp() {
		assessmentService = new StubAssessmentService();
		resultService = new StubAssessmentResultService();
		responseService = new StubResponseService();
		answerOptionService = new StubAnswerOptionService();
		scoringService = new ScoringService(new ConfigurableScoringEngine());

		// Seed an active ADHD assessment (maxScore 72, SEVERE >= 36)
		Assessment a = new Assessment();
		a.setId(ASSESSMENT_ID);
		a.setName("ADHD");
		a.setType("ADHD");
		a.setMaxScore(72);
		a.setActive(true);
		assessmentService.put(a);

		// Seed answer options with known scoreWeights — these are the source of truth
		seedOption("opt-0", 0);
		seedOption("opt-1", 1);
		seedOption("opt-2", 2);
		seedOption("opt-3", 3);
		seedOption("opt-4", 4);

		engine = new AssessmentEngine(
			assessmentService,
			resultService,
			responseService,
			scoringService,
			answerOptionService
		);
	}

	private void seedOption(String id, int weight) {
		AnswerOption o = new AnswerOption();
		o.setId(id);
		o.setText("opt " + weight);
		o.setOrder(weight);
		o.setScoreWeight(weight);
		answerOptionService.put(o);
	}

	// ── Score injection — the core P0-3 regression tests ──────────────────────

	@Test
	void clientInjectedScoreIsIgnoredAndServerWeightUsed() {
		// Attacker picks the lowest-weight option (0) but injects score=999 on each.
		List<Response> responses = new ArrayList<>();
		for (int i = 0; i < 5; i++) {
			responses.add(response("q" + i, "opt-0", 999));
		}

		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));

		assertTrue(evalResult.isCompleted(), () -> "evaluation failed: " + evalResult.getMessage());
		// Server-side score is 5 × 0 = 0, NOT 5 × 999 = 4995 (then clamped to 72).
		assertEquals(0, evalResult.getScoringResult().getTotalScore());
		assertEquals(0, evalResult.getAssessmentResult().getTotalScore());
		assertEquals("MINIMAL", evalResult.getScoringResult().getSeverityLevel());
	}

	@Test
	void injectedScoreCannotEscalateSeverityBeyondServerComputation() {
		// Pick all opt-1 (weight 1) but inject 999. Server computes 18 × 1 = 18 → MILD.
		List<Response> responses = new ArrayList<>();
		for (int i = 0; i < 18; i++) {
			responses.add(response("q" + i, "opt-1", 999));
		}

		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));

		assertTrue(evalResult.isCompleted());
		assertEquals(18, evalResult.getScoringResult().getTotalScore());
		assertEquals("MILD", evalResult.getScoringResult().getSeverityLevel());
		// And the persisted Response rows must reflect the hydrated weight, not 999.
		for (Response saved : responseService.getAll()) {
			assertEquals(1, saved.getScore(),
				"persisted response score must come from AnswerOption.scoreWeight, not client payload");
		}
	}

	@Test
	void negativeInjectedScoreCannotUnderflowTotal() {
		// Pick opt-4 (weight 4) for 10 responses → server total 40 → MODERATE.
		// Attacker injects -1000 hoping to underflow. Server ignores it.
		List<Response> responses = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			responses.add(response("q" + i, "opt-4", -1000));
		}

		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));

		assertTrue(evalResult.isCompleted());
		assertEquals(40, evalResult.getScoringResult().getTotalScore());
		assertEquals("SEVERE", evalResult.getScoringResult().getSeverityLevel());
	}

	@Test
	void totalScoreClampedAtMaxEvenIfWeightsExceedIt() {
		// 20 responses × opt-4 (weight 4) = 80. ADHD maxScore = 72 → clamped.
		List<Response> responses = new ArrayList<>();
		for (int i = 0; i < 20; i++) {
			responses.add(response("q" + i, "opt-4", 0));
		}

		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));

		assertTrue(evalResult.isCompleted());
		assertEquals(72, evalResult.getScoringResult().getTotalScore());
		assertEquals("SEVERE", evalResult.getScoringResult().getSeverityLevel());
	}

	@Test
	void unknownAnswerOptionCountsAsZero() {
		// hydrateScores: when AnswerOption lookup returns null, score becomes 0.
		List<Response> responses = new ArrayList<>();
		responses.add(response("q0", "opt-does-not-exist", 50));
		responses.add(response("q1", "opt-2", 99));

		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));

		assertTrue(evalResult.isCompleted());
		// 0 (missing option) + 2 (opt-2 weight) = 2
		assertEquals(2, evalResult.getScoringResult().getTotalScore());
	}

	@Test
	void nullSelectedOptionForcesScoreToZero() {
		// hydrateScores: response with no selectedOptionId → score 0.
		List<Response> responses = new ArrayList<>();
		Response r = new Response();
		r.setQuestionId("q0");
		r.setSelectedOptionId(null);
		r.setTextAnswer("some free text");
		r.setScore(777); // injected; must be ignored
		responses.add(r);
		responses.add(response("q1", "opt-3", 0));

		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));

		assertTrue(evalResult.isCompleted());
		assertEquals(3, evalResult.getScoringResult().getTotalScore());
	}

	// ── Guardrails on the orchestration around the fix ────────────────────────

	@Test
	void evaluateRejectsUnknownAssessment() {
		AssessmentEvaluationRequest req = new AssessmentEvaluationRequest(
			"does-not-exist",
			"Test User",
			"test@psyche.io",
			List.of(response("q0", "opt-1", 999)),
			Instant.now(),
			null
		);
		AssessmentEvaluationResult evalResult = engine.evaluate(req);
		assertFalse(evalResult.isCompleted());
		assertTrue(evalResult.getMessage().contains("Assessment not found"));
	}

	@Test
	void evaluateRejectsInactiveAssessment() {
		Assessment inactive = new Assessment();
		inactive.setId("inactive");
		inactive.setName("Inactive");
		inactive.setType("ADHD");
		inactive.setMaxScore(72);
		inactive.setActive(false);
		assessmentService.put(inactive);

		AssessmentEvaluationRequest req = new AssessmentEvaluationRequest(
			"inactive",
			"Test User",
			"test@psyche.io",
			List.of(response("q0", "opt-1", 999)),
			Instant.now(),
			null
		);
		AssessmentEvaluationResult evalResult = engine.evaluate(req);
		assertFalse(evalResult.isCompleted());
		assertTrue(evalResult.getMessage().contains("not active"));
	}

	@Test
	void evaluateRejectsEmptyResponses() {
		AssessmentEvaluationResult evalResult = engine.evaluate(request(List.of()));
		assertFalse(evalResult.isCompleted());
		assertTrue(evalResult.getMessage().contains("No responses"));
	}

	@Test
	void persistedResponsesAreLinkedToCreatedResult() {
		List<Response> responses = List.of(
			response("q0", "opt-2", 999),
			response("q1", "opt-3", 999)
		);
		AssessmentEvaluationResult evalResult = engine.evaluate(request(responses));
		assertTrue(evalResult.isCompleted());

		String resultId = evalResult.getAssessmentResult().getId();
		assertNotNull(resultId);
		List<Response> saved = responseService.getAll();
		assertEquals(2, saved.size());
		for (Response r : saved) {
			assertEquals(resultId, r.getResultId(),
				"saved responses must be linked to the generated result id");
		}
	}

	// ── Helpers ───────────────────────────────────────────────────────────────

	private AssessmentEvaluationRequest request(List<Response> responses) {
		return new AssessmentEvaluationRequest(
			ASSESSMENT_ID,
			"Test User",
			"test@psyche.io",
			responses,
			Instant.now(),
			null
		);
	}

	private Response response(String questionId, String selectedOptionId, int injectedScore) {
		Response r = new Response();
		r.setQuestionId(questionId);
		r.setSelectedOptionId(selectedOptionId);
		r.setScore(injectedScore); // attacker payload — must be overwritten by hydrateScores
		return r;
	}

	// ── In-memory stubs that bypass Panache ───────────────────────────────────

	static class StubAssessmentService extends AssessmentService {
		private final Map<String, Assessment> store = new HashMap<>();

		void put(Assessment a) { store.put(a.getId(), a); }

		@Override
		public Assessment findById(String id) { return store.get(id); }
	}

	static class StubAnswerOptionService extends AnswerOptionService {
		private final Map<String, AnswerOption> store = new HashMap<>();

		void put(AnswerOption o) { store.put(o.getId(), o); }

		@Override
		public AnswerOption findById(String id) { return store.get(id); }
	}

	static class StubAssessmentResultService extends AssessmentResultService {
		@Override
		public AssessmentResult create(AssessmentResult result) {
			if (result.getId() == null) {
				result.setId(UUID.randomUUID().toString());
			}
			return result;
		}
	}

	static class StubResponseService extends ResponseService {
		private final List<Response> saved = new ArrayList<>();

		@Override
		public Response create(Response response) {
			if (response.getId() == null) {
				response.setId(UUID.randomUUID().toString());
			}
			saved.add(response);
			return response;
		}

		List<Response> getAll() { return saved; }
	}
}
