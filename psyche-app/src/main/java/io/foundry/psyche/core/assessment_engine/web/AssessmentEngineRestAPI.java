package io.foundry.psyche.core.assessment_engine.web;

import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationRequest;
import io.foundry.psyche.core.assessment_engine.AssessmentEvaluationResult;
import io.foundry.psyche.core.assessment_engine.service.AssessmentEngine;
import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.response.model.Response;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.time.Instant;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/assessment-engine")
public class AssessmentEngineRestAPI {

	private final AssessmentEngine assessmentEngine;

	@Inject
	public AssessmentEngineRestAPI(AssessmentEngine assessmentEngine) {
		this.assessmentEngine = assessmentEngine;
	}

	@POST
	@Path("/start")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public AssessmentResult startAssessment(
			StartAssessmentRequest request,
			@Context SecurityContext securityContext) {
		String participantEmail = resolveEmail(request.participantEmail(), securityContext);
		return assessmentEngine.startAssessment(request.assessmentId(), request.participantName(), participantEmail);
	}

	@POST
	@Path("/evaluate")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public jakarta.ws.rs.core.Response evaluate(
			EvaluateRequest request,
			@Context SecurityContext securityContext) {
		String participantEmail = resolveEmail(request.participantEmail(), securityContext);
		AssessmentEvaluationRequest evalRequest = new AssessmentEvaluationRequest(
			request.assessmentId(),
			request.participantName(),
			participantEmail,
			request.responses(),
			Instant.now(),
			null
		);
		AssessmentEvaluationResult result = assessmentEngine.evaluate(evalRequest);
		if (!result.isCompleted()) {
			return jakarta.ws.rs.core.Response.status(422).entity(result).build();
		}
		return jakarta.ws.rs.core.Response.ok(result).build();
	}

	@POST
	@Path("/submit")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public SubmitResponse submitResponses(SubmitRequest request) {
		String resultId = assessmentEngine.submitResponses(
			request.assessmentId(),
			request.resultId(),
			request.responses()
		);
		return new SubmitResponse(resultId, "Responses submitted successfully");
	}

	// Participants use their own identity from the token; admins/clinicians can specify an email explicitly
	private String resolveEmail(String requestEmail, SecurityContext securityContext) {
		if (securityContext.isUserInRole("psyche-participant")) {
			return securityContext.getUserPrincipal().getName();
		}
		return requestEmail;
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

	public record SubmitResponse(String resultId, String message) {}
}
