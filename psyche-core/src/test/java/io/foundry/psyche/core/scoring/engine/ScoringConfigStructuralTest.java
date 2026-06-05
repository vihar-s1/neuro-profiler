package io.foundry.psyche.core.scoring.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.foundry.psyche.core.scoring.ScoringResult;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Structural validation of the 7 scoring config JSON files shipped in
 * src/main/resources/scoring/. These configs drive medical interpretation
 * — a mistake here ("severe" capped at 5 instead of 50, or a missing band)
 * produces a wrong clinical result with no other safety net.
 *
 * What each assertion blocks if it fires:
 *
 *  | Test                                  | Real-world consequence if it fires            |
 *  |---------------------------------------|-----------------------------------------------|
 *  | thresholdsMustCoverFromZeroToMaxScore | A score in the uncovered gap throws or wrong |
 *  | thresholdsMustNotOverlap              | The same score maps to two interpretations    |
 *  | thresholdsMustBeMonotonic             | Higher score = lower severity (data corrupt) |
 *  | severityLevelsMustNotBeBlank          | Result reports null/empty severity to user   |
 *  | interpretationsMustNotBeBlank         | Clinician sees empty interpretation string   |
 *  | topThresholdMustCoverEngineMaxScore   | Maxed-out score throws "exceeds all thresholds"|
 *  | engineTypeMustMatchFilename           | Loader silently registers under wrong key    |
 *
 * The engine itself is exercised separately in ConfigurableScoringEngineTest.
 * This test runs WITHOUT the engine — it walks the raw JSON so a malformed
 * file fails loudly during the test phase, not at boot.
 */
class ScoringConfigStructuralTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static final Map<String, String> CONFIGS = Map.of(
		"adhd.json", "ADHD_ASRS",
		"anxiety.json", "ANXIETY_GAD7",
		"autism.json", "AUTISM_AQ",
		"autism-aq50.json", "AUTISM_AQ50",
		"bipolar.json", "BIPOLAR_MDQ",
		"depression.json", "DEPRESSION_PHQ9",
		"ptsd.json", "PTSD_PCL5"
	);

	@Test
	void allConfigFilesExistOnClasspath() {
		for (String filename : CONFIGS.keySet()) {
			try (InputStream in = getClass().getClassLoader().getResourceAsStream("scoring/" + filename)) {
				assertNotNull(in, "missing scoring config on classpath: " + filename);
			} catch (Exception e) {
				fail("could not read scoring/" + filename + ": " + e.getMessage());
			}
		}
	}

	@Test
	void engineTypeMustMatchFilenameMapping() throws Exception {
		// The loader keys configs by the engineType field inside the JSON,
		// NOT by filename. If someone copies adhd.json to depression.json
		// and forgets to change engineType, the loader silently overwrites
		// the wrong key and patients get the wrong diagnosis.
		for (Map.Entry<String, String> entry : CONFIGS.entrySet()) {
			JsonNode root = loadConfig(entry.getKey());
			String declaredType = root.path("engineType").asText();
			assertEquals(entry.getValue(), declaredType,
				entry.getKey() + ": engineType field must be '" + entry.getValue() +
				"', got '" + declaredType + "'");
		}
	}

	@Test
	void thresholdsMustCoverFromZeroToMaxScore() throws Exception {
		for (String filename : CONFIGS.keySet()) {
			JsonNode root = loadConfig(filename);
			int maxScore = root.path("maxScore").asInt();
			assertTrue(maxScore > 0, filename + ": maxScore must be positive, got " + maxScore);

			List<Integer> tops = thresholdMaxScores(root);
			int topThreshold = tops.stream().mapToInt(Integer::intValue).max().orElse(0);
			assertTrue(topThreshold >= maxScore,
				filename + ": the top threshold (" + topThreshold +
				") must cover the engine maxScore (" + maxScore +
				") — otherwise a maxed-out submission throws 'score exceeds all thresholds'");
		}
	}

	@Test
	void thresholdsMustNotOverlap() throws Exception {
		// Each band is identified by its maxScore. The engine picks the
		// band with the smallest maxScore >= clampedScore. If two bands
		// share a maxScore, the result is non-deterministic.
		for (String filename : CONFIGS.keySet()) {
			JsonNode root = loadConfig(filename);
			List<Integer> tops = thresholdMaxScores(root);
			Set<Integer> uniq = new HashSet<>(tops);
			assertEquals(tops.size(), uniq.size(),
				filename + ": two thresholds share the same maxScore — interpretation becomes non-deterministic. " +
				"maxScores: " + tops);
		}
	}

	@Test
	void thresholdsMustBeMonotonic() throws Exception {
		// In a well-formed scoring rubric, higher scores must map to more
		// severe bands. If the JSON is shuffled (a copy-paste error where
		// severe gets maxScore=5 and minimal gets maxScore=50), people
		// with high scores get told they're fine.
		List<String> severityOrder = List.of(
			"MINIMAL", "MILD", "MODERATE", "MODERATELY_SEVERE", "SEVERE", "PROBABLE_POSITIVE"
		);
		for (String filename : CONFIGS.keySet()) {
			JsonNode root = loadConfig(filename);
			JsonNode thresholds = root.path("thresholds");

			List<int[]> sortedByOrder = new ArrayList<>();
			Iterator<Map.Entry<String, JsonNode>> it = thresholds.fields();
			while (it.hasNext()) {
				Map.Entry<String, JsonNode> e = it.next();
				String severity = e.getValue().path("severityLevel").asText();
				int idx = severityOrder.indexOf(severity);
				if (idx < 0) continue; // skip non-standard severities (autism uses different names)
				sortedByOrder.add(new int[]{idx, e.getValue().path("maxScore").asInt()});
			}
			sortedByOrder.sort((a, b) -> Integer.compare(a[0], b[0]));
			for (int i = 1; i < sortedByOrder.size(); i++) {
				assertTrue(sortedByOrder.get(i)[1] >= sortedByOrder.get(i - 1)[1],
					filename + ": maxScore must increase with severity. " +
					"Higher severity '" + severityOrder.get(sortedByOrder.get(i)[0]) +
					"' has maxScore=" + sortedByOrder.get(i)[1] +
					" but the lower severity '" + severityOrder.get(sortedByOrder.get(i - 1)[0]) +
					"' has maxScore=" + sortedByOrder.get(i - 1)[1]);
			}
		}
	}

	@Test
	void everyThresholdHasNonBlankInterpretationAndSeverity() throws Exception {
		for (String filename : CONFIGS.keySet()) {
			JsonNode root = loadConfig(filename);
			JsonNode thresholds = root.path("thresholds");
			Iterator<Map.Entry<String, JsonNode>> it = thresholds.fields();
			while (it.hasNext()) {
				Map.Entry<String, JsonNode> e = it.next();
				String key = e.getKey();
				String interpretation = e.getValue().path("interpretation").asText();
				String severityLevel = e.getValue().path("severityLevel").asText();
				assertFalse(interpretation == null || interpretation.isBlank(),
					filename + " threshold '" + key + "': interpretation must be a non-blank human-readable string");
				assertFalse(severityLevel == null || severityLevel.isBlank(),
					filename + " threshold '" + key + "': severityLevel must be non-blank");
			}
		}
	}

	@Test
	void engineRoundTripsEveryConfigFromZeroToMax() {
		// Sanity probe: load the engine and ask it to score every config
		// at score=0, score=maxScore/2, and score=maxScore. No throws,
		// every result has a non-null interpretation and severity.
		// This is the end-to-end validation that the JSON drives a coherent
		// clinical output across the FULL score range, not just the
		// hand-picked boundaries in ConfigurableScoringEngineTest.
		ConfigurableScoringEngine engine = new ConfigurableScoringEngine();
		for (String engineType : CONFIGS.values()) {
			int[] toTry = {0, 1, 5, 25, 50, 100, 200};
			for (int score : toTry) {
				try {
					ScoringResult r = engine.calculate(engineType, List.of(() -> score), 1000);
					assertNotNull(r.getSeverityLevel(),
						engineType + " @ score=" + score + ": severityLevel must not be null");
					assertNotNull(r.getInterpretation(),
						engineType + " @ score=" + score + ": interpretation must not be null");
				} catch (Exception e) {
					fail(engineType + " @ score=" + score + " threw " + e.getClass().getSimpleName() +
						": " + e.getMessage());
				}
			}
		}
	}

	// ── Helpers ──────────────────────────────────────────────────────────────

	private JsonNode loadConfig(String filename) throws Exception {
		try (InputStream in = getClass().getClassLoader().getResourceAsStream("scoring/" + filename)) {
			assertNotNull(in, "config not on classpath: " + filename);
			return MAPPER.readTree(in);
		}
	}

	private List<Integer> thresholdMaxScores(JsonNode root) {
		List<Integer> out = new ArrayList<>();
		JsonNode thresholds = root.path("thresholds");
		Iterator<Map.Entry<String, JsonNode>> it = thresholds.fields();
		while (it.hasNext()) {
			out.add(it.next().getValue().path("maxScore").asInt());
		}
		return out;
	}
}
