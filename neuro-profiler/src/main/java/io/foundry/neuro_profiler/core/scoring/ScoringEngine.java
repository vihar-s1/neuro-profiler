package io.foundry.neuro_profiler.core.scoring;

import io.foundry.neuro_profiler.domain.response.model.Response;
import java.util.List;

/**
 * Interface for scoring engines
 * Each assessment type can use a specific scoring engine
 */
public interface ScoringEngine {

	/**
	 * Get the type identifier for this scoring engine
	 */
	String getType();

	/**
	 * Calculate score for an assessment
	 * @param engineType The specific scoring engine type to use
	 * @param responses List of user responses
	 * @param maxScore Maximum possible score
	 * @return Scoring result with interpretation
	 */
	ScoringResult calculate(String engineType, List<Response> responses, int maxScore);

	/**
	 * Get interpretation thresholds for a specific engine type
	 */
	ScoringThresholds getThresholds(String engineType);

	record ScoringThresholds(
		int minimalThreshold,
		int mildThreshold,
		int moderateThreshold,
		int severeThreshold
	) {}
}
