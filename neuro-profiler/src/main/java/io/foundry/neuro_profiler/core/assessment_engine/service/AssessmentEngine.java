package io.foundry.neuro_profiler.core.assessment_engine.service;

import io.foundry.neuro_profiler.core.assessment_engine.AssessmentEvaluationRequest;
import io.foundry.neuro_profiler.core.assessment_engine.AssessmentEvaluationResult;
import io.foundry.neuro_profiler.core.scoring.ScoringResult;
import io.foundry.neuro_profiler.core.scoring.service.ScoringService;
import io.foundry.neuro_profiler.domain.assessment.client.service.AssessmentService;
import io.foundry.neuro_profiler.domain.assessment.model.Assessment;
import io.foundry.neuro_profiler.domain.assessment_result.client.service.AssessmentResultService;
import io.foundry.neuro_profiler.domain.assessment_result.model.AssessmentResult;
import io.foundry.neuro_profiler.domain.response.client.service.ResponseService;
import io.foundry.neuro_profiler.domain.response.model.Response;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;

/**
 * Assessment Engine - Orchestrates assessment evaluation
 * Takes assessment and responses as input, evaluates using scoring engine,
 * and generates final assessment result
 */
@Singleton
public class AssessmentEngine {

	private final AssessmentService assessmentService;
	private final AssessmentResultService assessmentResultService;
	private final ResponseService responseService;
	private final ScoringService scoringService;

	@Inject
	public AssessmentEngine(
			AssessmentService assessmentService,
			AssessmentResultService assessmentResultService,
			ResponseService responseService,
			ScoringService scoringService) {
		this.assessmentService = assessmentService;
		this.assessmentResultService = assessmentResultService;
		this.responseService = responseService;
		this.scoringService = scoringService;
	}

	/**
	 * Evaluate an assessment submission
	 */
	@Transactional
	public AssessmentEvaluationResult evaluate(AssessmentEvaluationRequest request) {
		try {
			// 1. Load assessment
			Assessment assessment = assessmentService.findById(request.getAssessmentId());
			if (assessment == null) {
				return AssessmentEvaluationResult.failure("Assessment not found: " + request.getAssessmentId());
			}

			if (!assessment.isActive()) {
				return AssessmentEvaluationResult.failure("Assessment is not active");
			}

			// 2. Validate responses
			if (request.getResponses() == null || request.getResponses().isEmpty()) {
				return AssessmentEvaluationResult.failure("No responses provided");
			}

			// 3. Save individual responses
			String resultId = saveResponses(request.getResponses());

			// 4. Calculate score using the appropriate scoring engine
			String scoringEngineType = getScoringEngineType(assessment);
			ScoringResult scoringResult = scoringService.calculate(
				scoringEngineType,
				request.getResponses(),
				assessment.getMaxScore() != null ? assessment.getMaxScore() : 100
			);

			// 5. Create assessment result
			AssessmentResult result = createAssessmentResult(
				request,
				assessment,
				scoringResult,
				resultId
			);

			return AssessmentEvaluationResult.success(result, scoringResult);

		} catch (Exception e) {
			return AssessmentEvaluationResult.failure("Evaluation failed: " + e.getMessage());
		}
	}

	/**
	 * Start a new assessment session (create result record in IN_PROGRESS state)
	 */
	@Transactional
	public AssessmentResult startAssessment(String assessmentId, String participantName, String participantEmail) {
		Assessment assessment = assessmentService.findById(assessmentId);
		if (assessment == null) {
			throw new IllegalArgumentException("Assessment not found: " + assessmentId);
		}

		AssessmentResult result = new AssessmentResult();
		result.setAssessmentId(assessmentId);
		result.setParticipantName(participantName);
		result.setParticipantEmail(participantEmail);
		result.setStartTime(java.time.Instant.now());
		result.setStatus(AssessmentResult.ResultStatus.IN_PROGRESS.name());

		return assessmentResultService.create(result);
	}

	/**
	 * Submit responses for an assessment
	 */
	@Transactional
	public String submitResponses(String assessmentId, String resultId, List<Response> responses) {
		// Save responses
		String responseId = saveResponses(responses);

		// Update result status
		AssessmentResult result = assessmentResultService.findById(resultId);
		if (result != null) {
			result.setStatus(AssessmentResult.ResultStatus.COMPLETED.name());
			result.setEndTime(java.time.Instant.now());
			assessmentResultService.update(resultId, result);
		}

		return responseId;
	}

	private String saveResponses(List<Response> responses) {
		String resultId = null;
		for (Response response : responses) {
			Response saved = responseService.create(response);
			if (saved != null && resultId == null) {
				resultId = saved.getResultId();
			}
		}
		return resultId != null ? resultId : UUID.randomUUID().toString();
	}

	private String getScoringEngineType(Assessment assessment) {
		// Try to get scoring engine type from assessment type
		if (assessment.getType() != null) {
			switch (assessment.getType().toUpperCase()) {
				case "ADHD":
					return "ADHD_ASRS";
				case "ANXIETY":
					return "ANXIETY_GAD7";
				case "AUTISM":
					return "AUTISM_AQ";
				case "BIPOLAR":
					return "BIPOLAR_MDQ";
				case "DEPRESSION":
					return "DEPRESSION_PHQ9";
				case "PTSD":
					return "PTSD_PCL5";
				default:
					// Default to simple sum scoring
					return "ADHD_ASRS";
			}
		}
		return "ADHD_ASRS";
	}

	private AssessmentResult createAssessmentResult(
			AssessmentEvaluationRequest request,
			Assessment assessment,
			ScoringResult scoringResult,
			String resultId) {

		AssessmentResult result = new AssessmentResult();
		result.setAssessmentId(request.getAssessmentId());
		result.setParticipantName(request.getParticipantName());
		result.setParticipantEmail(request.getParticipantEmail());
		result.setStartTime(request.getStartTime());
		result.setEndTime(request.getEndTime());
		result.setTotalScore(scoringResult.getTotalScore());
		result.setMaxPossibleScore(scoringResult.getMaxPossibleScore());
		result.setInterpretation(scoringResult.getInterpretation());
		result.setStatus(AssessmentResult.ResultStatus.COMPLETED.name());

		return assessmentResultService.create(result);
	}
}
