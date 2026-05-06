package io.foundry.psyche.core.scoring;

import java.util.List;

public interface ScoringEngine {

	String getType();

	ScoringResult calculate(String engineType, List<? extends ScoredResponse> responses, int maxScore);

	ScoringThresholds getThresholds(String engineType);

	record ScoringThresholds(
		int minimalThreshold,
		int mildThreshold,
		int moderateThreshold,
		int severeThreshold
	) {}
}
