package io.foundry.neuro_profiler.core.assessment_engine;

import io.foundry.neuro_profiler.core.scoring.ScoringResult;
import io.foundry.neuro_profiler.domain.assessment_result.model.AssessmentResult;

/**
 * Result of an assessment evaluation
 */
public class AssessmentEvaluationResult {
	private final AssessmentResult assessmentResult;
	private final ScoringResult scoringResult;
	private final boolean completed;
	private final String message;

	public AssessmentEvaluationResult(
			AssessmentResult assessmentResult,
			ScoringResult scoringResult,
			boolean completed,
			String message) {
		this.assessmentResult = assessmentResult;
		this.scoringResult = scoringResult;
		this.completed = completed;
		this.message = message;
	}

	public AssessmentResult getAssessmentResult() {
		return assessmentResult;
	}

	public ScoringResult getScoringResult() {
		return scoringResult;
	}

	public boolean isCompleted() {
		return completed;
	}

	public String getMessage() {
		return message;
	}

	public static AssessmentEvaluationResult success(
			AssessmentResult result,
			ScoringResult score) {
		return new AssessmentEvaluationResult(result, score, true, "Assessment completed successfully");
	}

	public static AssessmentEvaluationResult failure(String message) {
		return new AssessmentEvaluationResult(null, null, false, message);
	}
}
