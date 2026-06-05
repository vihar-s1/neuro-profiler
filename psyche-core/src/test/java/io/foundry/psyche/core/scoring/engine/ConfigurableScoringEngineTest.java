package io.foundry.psyche.core.scoring.engine;

import io.foundry.psyche.core.scoring.ScoredResponse;
import io.foundry.psyche.core.scoring.ScoringResult;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurableScoringEngineTest {

	private ConfigurableScoringEngine engine;

	@BeforeEach
	void setUp() {
		engine = new ConfigurableScoringEngine();
	}

	// ── Config loading ────────────────────────────────────────────────────────

	@Test
	void allSevenConfigsLoad() {
		List<String> configs = engine.getAvailableConfigs();
		assertEquals(7, configs.size());
		assertTrue(engine.hasConfig("ADHD_ASRS"));
		assertTrue(engine.hasConfig("ANXIETY_GAD7"));
		assertTrue(engine.hasConfig("AUTISM_AQ"));
		assertTrue(engine.hasConfig("AUTISM_AQ50"));
		assertTrue(engine.hasConfig("BIPOLAR_MDQ"));
		assertTrue(engine.hasConfig("DEPRESSION_PHQ9"));
		assertTrue(engine.hasConfig("PTSD_PCL5"));
	}

	@Test
	void unknownEngineTypeThrows() {
		assertThrows(IllegalArgumentException.class,
			() -> engine.calculate("DOES_NOT_EXIST", responses(5), 100));
	}

	// ── Score clamping ────────────────────────────────────────────────────────

	@Test
	void scoreAboveMaxIsClamped() {
		// ADHD maxScore=72; inject 18 responses × score 10 = 180 (way above max)
		ScoringResult result = engine.calculate("ADHD_ASRS", responses(10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10), 72);
		assertEquals(72, result.getTotalScore());
		assertEquals("SEVERE", result.getSeverityLevel());
	}

	@Test
	void negativeScoreIsClampedToZero() {
		ScoringResult result = engine.calculate("ADHD_ASRS", responses(-50), 72);
		assertEquals(0, result.getTotalScore());
		assertEquals("MINIMAL", result.getSeverityLevel());
	}

	@Test
	void nullScoreCountsAsZero() {
		ScoredResponse nullScore = () -> null;
		ScoringResult result = engine.calculate("ADHD_ASRS", List.of(nullScore), 72);
		assertEquals(0, result.getTotalScore());
	}

	@Test
	void emptyResponsesScoreZeroDeterministically() {
		// The scoring engine is a pure function. It MUST handle an empty
		// response list without crashing — otherwise the AssessmentEngine
		// orchestration layer (which DOES reject empty responses, see
		// AssessmentEngineScoreInjectionTest.evaluateRejectsEmptyResponses)
		// would be the only thing keeping a NPE off the wire.
		ScoringResult result = engine.calculate("ADHD_ASRS", List.of(), 72);
		assertEquals(0, result.getTotalScore());
		assertEquals("MINIMAL", result.getSeverityLevel());
	}

	// ── ADHD_ASRS thresholds (maxScore=72: 0-11 MINIMAL, 12-23 MILD, 24-35 MODERATE, 36-72 SEVERE) ──

	@Test
	void adhd_boundaryMinimalTop() {
		ScoringResult r = engine.calculate("ADHD_ASRS", responses(11), 72);
		assertEquals(11, r.getTotalScore());
		assertEquals("MINIMAL", r.getSeverityLevel());
	}

	@Test
	void adhd_boundaryMildBottom() {
		ScoringResult r = engine.calculate("ADHD_ASRS", responses(12), 72);
		assertEquals(12, r.getTotalScore());
		assertEquals("MILD", r.getSeverityLevel());
	}

	@Test
	void adhd_boundaryMildTop() {
		ScoringResult r = engine.calculate("ADHD_ASRS", responses(23), 72);
		assertEquals("MILD", r.getSeverityLevel());
	}

	@Test
	void adhd_boundaryModerateBottom() {
		ScoringResult r = engine.calculate("ADHD_ASRS", responses(24), 72);
		assertEquals("MODERATE", r.getSeverityLevel());
	}

	@Test
	void adhd_boundaryModerateTop() {
		ScoringResult r = engine.calculate("ADHD_ASRS", responses(35), 72);
		assertEquals("MODERATE", r.getSeverityLevel());
	}

	@Test
	void adhd_boundarySevereBottom() {
		ScoringResult r = engine.calculate("ADHD_ASRS", responses(36), 72);
		assertEquals("SEVERE", r.getSeverityLevel());
	}

	// ── DEPRESSION_PHQ9 thresholds (maxScore=27: 0-4 MINIMAL, 5-9 MILD, 10-14 MODERATE, 15-19 MODERATELY_SEVERE, 20-27 SEVERE) ──

	@Test
	void depression_minimal() {
		ScoringResult r = engine.calculate("DEPRESSION_PHQ9", responses(4), 27);
		assertEquals("MINIMAL", r.getSeverityLevel());
	}

	@Test
	void depression_mild() {
		ScoringResult r = engine.calculate("DEPRESSION_PHQ9", responses(5), 27);
		assertEquals("MILD", r.getSeverityLevel());
	}

	@Test
	void depression_moderate() {
		ScoringResult r = engine.calculate("DEPRESSION_PHQ9", responses(10), 27);
		assertEquals("MODERATE", r.getSeverityLevel());
	}

	@Test
	void depression_moderatelySevere() {
		ScoringResult r = engine.calculate("DEPRESSION_PHQ9", responses(15), 27);
		assertEquals("MODERATELY_SEVERE", r.getSeverityLevel());
	}

	@Test
	void depression_severe() {
		ScoringResult r = engine.calculate("DEPRESSION_PHQ9", responses(20), 27);
		assertEquals("SEVERE", r.getSeverityLevel());
	}

	@Test
	void depression_clampAboveMax() {
		ScoringResult r = engine.calculate("DEPRESSION_PHQ9", responses(999), 27);
		assertEquals(27, r.getTotalScore());
		assertEquals("SEVERE", r.getSeverityLevel());
	}

	// (Removed two tests that pinned ScoringResult.details map keys — no
	// main-code consumer reads them, so the assertions enshrined implementation
	// detail without protecting any user-visible behavior. If the OpenAPI work
	// in task #16 surfaces a frontend dependency on a specific key, re-add a
	// targeted test then.)

	// ── Helpers ───────────────────────────────────────────────────────────────

	private List<ScoredResponse> responses(int... scores) {
		return java.util.Arrays.stream(scores)
			.mapToObj(s -> (ScoredResponse) () -> s)
			.toList();
	}
}
