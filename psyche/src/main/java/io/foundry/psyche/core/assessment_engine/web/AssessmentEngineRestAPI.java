package io.foundry.psyche.core.assessment_engine.web;

import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationRequest;
import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationResult;
import io.foundry.psyche.core.assessment_engine.service.AssessmentEngine;
import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.response.model.Response;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.time.Instant;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/internal/assessment-engine")
public class AssessmentEngineRestAPI {

	private final AssessmentEngine assessmentEngine;

	@Inject
	public AssessmentEngineRestAPI(AssessmentEngine assessmentEngine) {
		this.assessmentEngine = assessmentEngine;
	}

	/**
	 * Start a new assessment session
	 */
	@POST
	@Path("/start")
	public AssessmentResult startAssessment(StartAssessmentRequest request) {
		return assessmentEngine.startAssessment(
			request.assessmentId(),
			request.participantName(),
			request.participantEmail()
		);
	}

	/**
	 * Submit responses and evaluate assessment
	 */
	@POST
	@Path("/evaluate")
	public jakarta.ws.rs.core.Response evaluate(EvaluateRequest request) {
		Instant startTime = Instant.now();
		AssessmentEvaluationRequest evalRequest = new AssessmentEvaluationRequest(
			request.assessmentId(),
			request.participantName(),
			request.participantEmail(),
			request.responses(),
			startTime,
			null
		);
		AssessmentEvaluationResult result = assessmentEngine.evaluate(evalRequest);
		if (!result.isCompleted()) {
			return jakarta.ws.rs.core.Response.status(422).entity(result).build();
		}
		return jakarta.ws.rs.core.Response.ok(result).build();
	}

	/**
	 * Submit responses for an in-progress assessment
	 */
	@POST
	@Path("/submit")
	public SubmitResponse submitResponses(SubmitRequest request) {
		String responseId = assessmentEngine.submitResponses(
			request.assessmentId(),
			request.resultId(),
			request.responses()
		);
		return new SubmitResponse(responseId, "Responses submitted successfully");
	}

	public record StartAssessmentRequest(
		String assessmentId,
		String participantName,
		String participantEmail
	) {}

	public record EvaluateRequest(
		String assessmentId,
		String participantName,
		String participantEmail,
		List<Response> responses
	) {}

	public record SubmitRequest(
		String assessmentId,
		String resultId,
		List<Response> responses
	) {}

	public record SubmitResponse(String responseId, String message) {}
}
