package io.foundry.psyche.core.scoring.service;

import io.foundry.psyche.core.scoring.ScoredResponse;
import io.foundry.psyche.core.scoring.ScoringResult;
import io.foundry.psyche.core.scoring.engine.ConfigurableScoringEngine;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;

@Singleton
public class ScoringService {

	private final ConfigurableScoringEngine scoringEngine;

	@Inject
	public ScoringService(ConfigurableScoringEngine scoringEngine) {
		this.scoringEngine = scoringEngine;
	}

	public ScoringResult calculate(String engineType, List<? extends ScoredResponse> responses, int maxScore) {
		return scoringEngine.calculate(engineType, responses, maxScore);
	}

	/**
	 * Get all available scoring engine types
	 */
	public List<String> getAvailableEngines() {
		return scoringEngine.getAvailableConfigs();
	}

	/**
	 * Check if a scoring engine is available
	 */
	public boolean hasEngine(String engineType) {
		return scoringEngine.hasConfig(engineType);
	}
}
