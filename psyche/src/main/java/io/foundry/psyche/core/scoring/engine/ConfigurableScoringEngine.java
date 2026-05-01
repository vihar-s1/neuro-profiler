package io.foundry.psyche.core.scoring.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.foundry.psyche.core.scoring.ScoringEngine;
import io.foundry.psyche.core.scoring.ScoringResult;
import io.foundry.psyche.domain.response.model.Response;
import jakarta.inject.Singleton;
import java.io.InputStream;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Single configurable scoring engine
 * Reads scoring rules from JSON config files
 */
@Singleton
public class ConfigurableScoringEngine implements ScoringEngine {

	private final ObjectMapper objectMapper;
	private final Map<String, ScoringConfig> scoringConfigs;

	public ConfigurableScoringEngine() {
		this.objectMapper = new ObjectMapper();
		this.scoringConfigs = new HashMap<>();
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
				}
			} catch (Exception e) {
				System.err.println("Failed to load scoring config " + file + ": " + e.getMessage());
			}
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
	public ScoringResult calculate(String engineType, List<Response> responses, int maxScore) {
		ScoringConfig config = scoringConfigs.get(engineType);
		if (config == null) {
			throw new IllegalArgumentException("Unknown scoring engine type: " + engineType);
		}

		int totalScore = responses.stream()
			.mapToInt(Response::getScore)
			.sum();

		String interpretation;
		String severityLevel;

		ThresholdConfig matched = config.thresholds.values().stream()
			.filter(t -> totalScore <= t.maxScore)
			.min(Comparator.comparingInt(t -> t.maxScore))
			.orElse(null);

		if (matched != null) {
			interpretation = matched.interpretation;
			severityLevel = matched.severityLevel;
		} else {
			interpretation = "Score exceeds defined thresholds";
			severityLevel = "CRITICAL";
		}

		Map<String, Object> details = new HashMap<>();
		details.put("scoringMethod", config.scoringMethod);
		details.put("engineType", engineType);
		details.put("responseCount", responses.size());
		details.put("percentageScore", (totalScore * 100.0 / config.maxScore));

		return new ScoringResult(totalScore, config.maxScore, interpretation, severityLevel, details);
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

	// Config DTOs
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
