package io.foundry.neuro_profiler.core.scoring;

import java.util.Map;

/**
 * Result of a scoring calculation
 */
public class ScoringResult {
	private final int totalScore;
	private final int maxPossibleScore;
	private final String interpretation;
	private final String severityLevel;
	private final Map<String, Object> details;

	public ScoringResult(int totalScore, int maxPossibleScore, String interpretation,
			String severityLevel, Map<String, Object> details) {
		this.totalScore = totalScore;
		this.maxPossibleScore = maxPossibleScore;
		this.interpretation = interpretation;
		this.severityLevel = severityLevel;
		this.details = details;
	}

	public int getTotalScore() {
		return totalScore;
	}

	public int getMaxPossibleScore() {
		return maxPossibleScore;
	}

	public String getInterpretation() {
		return interpretation;
	}

	public String getSeverityLevel() {
		return severityLevel;
	}

	public Map<String, Object> getDetails() {
		return details;
	}
}
