package io.foundry.psyche.core.scoring.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.foundry.psyche.core.scoring.ScoredResponse;
import io.foundry.psyche.core.scoring.ScoringEngine;
import io.foundry.psyche.core.scoring.ScoringResult;
import jakarta.inject.Singleton;
import java.io.InputStream;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jboss.logging.Logger;

@Singleton
public class ConfigurableScoringEngine implements ScoringEngine {

	private static final Logger LOG = Logger.getLogger(ConfigurableScoringEngine.class);

	private final ObjectMapper objectMapper;
	private final Map<String, ScoringConfig> scoringConfigs;

	public ConfigurableScoringEngine() {
		this.objectMapper = new ObjectMapper();
		this.scoringConfigs = new ConcurrentHashMap<>();
		loadConfigs();
	}

	private void loadConfigs() {
		String[] configFiles = {
			"adhd.json",
			"anxiety.json",
			"autism.json",
			"autism-aq50.json",
			"bipolar.json",
			"depression.json",
			"ptsd.json"
		};

		for (String file : configFiles) {
			try (InputStream is = getClass().getClassLoader().getResourceAsStream("scoring/" + file)) {
				if (is != null) {
					ScoringConfig config = objectMapper.readValue(is, ScoringConfig.class);
					scoringConfigs.put(config.engineType, config);
				} else {
					LOG.errorf("Scoring config file not found: scoring/%s", file);
				}
			} catch (Exception e) {
				LOG.errorf(e, "Failed to load scoring config %s", file);
			}
		}

		if (scoringConfigs.size() != configFiles.length) {
			throw new IllegalStateException(
				"Scoring config load failed: expected " + configFiles.length + ", loaded " + scoringConfigs.size()
			);
		}
	}

	public void registerConfig(String engineType, ScoringConfig config) {
		scoringConfigs.put(engineType, config);
	}

	@Override
	public String getType() {
		return "CONFIGURABLE";
	}

	@Override
	public ScoringResult calculate(String engineType, List<? extends ScoredResponse> responses, int maxScore) {
		ScoringConfig config = scoringConfigs.get(engineType);
		if (config == null) {
			throw new IllegalArgumentException("Unknown scoring engine type: " + engineType);
		}

		int totalScore = responses.stream()
			.mapToInt(r -> r.getScore() != null ? r.getScore() : 0)
			.sum();

		int clampedScore = Math.max(0, Math.min(totalScore, config.maxScore));

		ThresholdConfig matched = config.thresholds.values().stream()
			.filter(t -> clampedScore <= t.maxScore)
			.min(Comparator.comparingInt(t -> t.maxScore))
			.orElseThrow(() -> new IllegalStateException(
				"Score " + clampedScore + " exceeds all thresholds for engine " + engineType
			));

		Map<String, Object> details = new HashMap<>();
		details.put("scoringMethod", config.scoringMethod);
		details.put("engineType", engineType);
		details.put("responseCount", responses.size());
		details.put("percentageScore", (clampedScore * 100.0 / config.maxScore));

		return new ScoringResult(clampedScore, config.maxScore, matched.interpretation, matched.severityLevel, details);
	}

	@Override
	public ScoringThresholds getThresholds(String engineType) {
		ScoringConfig config = scoringConfigs.get(engineType);
		if (config == null) {
			throw new IllegalArgumentException("Unknown scoring engine type: " + engineType);
		}

		ThresholdConfig minimal = config.thresholds.get("minimal");
		ThresholdConfig mild = config.thresholds.get("mild");
		ThresholdConfig moderate = config.thresholds.get("moderate");
		ThresholdConfig severe = config.thresholds.get("severe");

		return new ScoringThresholds(
			minimal != null ? minimal.maxScore : 0,
			mild != null ? mild.maxScore + 1 : 0,
			moderate != null ? moderate.maxScore + 1 : 0,
			severe != null ? severe.maxScore + 1 : 0
		);
	}

	public boolean hasConfig(String engineType) {
		return scoringConfigs.containsKey(engineType);
	}

	public List<String> getAvailableConfigs() {
		return scoringConfigs.keySet().stream().toList();
	}

	public static class ScoringConfig {
		public String engineType;
		public String name;
		public String description;
		public String scoringMethod;
		public int maxScore;
		public Map<String, ThresholdConfig> thresholds;
	}

	public static class ThresholdConfig {
		public int maxScore;
		public String interpretation;
		public String severityLevel;
	}
}
