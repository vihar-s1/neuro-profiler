package io.foundry.psyche.core.assessment_engine.service;

import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationRequest;
import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationResult;
import io.foundry.psyche.core.scoring.ScoringResult;
import io.foundry.psyche.core.scoring.service.ScoringService;
import io.foundry.psyche.domain.answer_option.model.AnswerOption;
import io.foundry.psyche.domain.answer_option.service.AnswerOptionService;
import io.foundry.psyche.domain.assessment.model.Assessment;
import io.foundry.psyche.domain.assessment.service.AssessmentService;
import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.assessment_result.service.AssessmentResultService;
import io.foundry.psyche.domain.response.model.Response;
import io.foundry.psyche.domain.response.service.ResponseService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import java.util.List;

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
	private final AnswerOptionService answerOptionService;

	@Inject
	public AssessmentEngine(
			AssessmentService assessmentService,
			AssessmentResultService assessmentResultService,
			ResponseService responseService,
			ScoringService scoringService,
			AnswerOptionService answerOptionService) {
		this.assessmentService = assessmentService;
		this.assessmentResultService = assessmentResultService;
		this.responseService = responseService;
		this.scoringService = scoringService;
		this.answerOptionService = answerOptionService;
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

			// 3. Hydrate scores server-side from AnswerOption.scoreWeight — ignores any client-sent value
			hydrateScores(request.getResponses());

			// 4. Calculate score
			String scoringEngineType = getScoringEngineType(assessment);
			ScoringResult scoringResult = scoringService.calculate(
				scoringEngineType,
				request.getResponses(),
				assessment.getMaxScore() != null ? assessment.getMaxScore() : 100
			);

			// 5. Persist result first — Hibernate generates the UUID
			AssessmentResult result = createAssessmentResult(request, assessment, scoringResult);

			// 6. Save responses linked to the persisted result's ID
			saveResponses(result.getId(), request.getResponses());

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
		hydrateScores(responses);
		saveResponses(resultId, responses);

		// Update result status
		AssessmentResult result = assessmentResultService.findById(resultId);
		if (result != null) {
			result.setStatus(AssessmentResult.ResultStatus.COMPLETED.name());
			result.setEndTime(java.time.Instant.now());
			assessmentResultService.update(resultId, result);
		}

		return resultId;
	}

	private void hydrateScores(List<Response> responses) {
		for (Response response : responses) {
			if (response.getSelectedOptionId() != null) {
				AnswerOption option = answerOptionService.findById(response.getSelectedOptionId());
				response.setScore(option != null ? option.getScoreWeight() : 0);
			} else {
				response.setScore(0);
			}
		}
	}

	private void saveResponses(String resultId, List<Response> responses) {
		for (Response response : responses) {
			response.setResultId(resultId);
			Response saved = responseService.create(response);
			if (saved == null) {
				throw new RuntimeException("Failed to save response for question: " + response.getQuestionId());
			}
		}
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
				case "AUTISM_AQ50":
					return "AUTISM_AQ50";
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
			ScoringResult scoringResult) {

		AssessmentResult result = new AssessmentResult();
		result.setAssessmentId(request.getAssessmentId());
		result.setParticipantName(request.getParticipantName());
		result.setParticipantEmail(request.getParticipantEmail());
		result.setStartTime(request.getStartTime());
		result.setEndTime(java.time.Instant.now());
		result.setTotalScore(scoringResult.getTotalScore());
		result.setMaxPossibleScore(scoringResult.getMaxPossibleScore());
		result.setInterpretation(scoringResult.getInterpretation());
		result.setStatus(AssessmentResult.ResultStatus.COMPLETED.name());

		return assessmentResultService.create(result);
	}
}
