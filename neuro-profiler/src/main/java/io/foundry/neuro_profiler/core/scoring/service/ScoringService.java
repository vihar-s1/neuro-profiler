package io.foundry.neuro_profiler.core.scoring.service;

import io.foundry.neuro_profiler.core.scoring.ScoringResult;
import io.foundry.neuro_profiler.core.scoring.engine.ConfigurableScoringEngine;
import io.foundry.neuro_profiler.domain.response.model.Response;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;

/**
 * Service for managing and executing scoring engines
 * Uses a single configurable engine with config-driven thresholds
 */
@Singleton
public class ScoringService {

	private final ConfigurableScoringEngine scoringEngine;

	@Inject
	public ScoringService(ConfigurableScoringEngine scoringEngine) {
		this.scoringEngine = scoringEngine;
	}

	/**
	 * Calculate score using the configurable engine
	 */
	public ScoringResult calculate(String engineType, List<Response> responses, int maxScore) {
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
