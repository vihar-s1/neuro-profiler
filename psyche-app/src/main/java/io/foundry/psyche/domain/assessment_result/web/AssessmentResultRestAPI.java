package io.foundry.psyche.domain.assessment_result.web;

import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.assessment_result.service.AssessmentResultService;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/assessment-result")
public class AssessmentResultRestAPI {

	@Inject AssessmentResultService assessmentResultService;

	@POST
	@RolesAllowed("psyche-admin")
	public AssessmentResult create(AssessmentResult result) {
		return assessmentResultService.create(result);
	}

	@GET
	@Path("/{id}")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public AssessmentResult findById(@PathParam("id") String id) {
		return assessmentResultService.findById(id);
	}

	@GET
	@Path("/assessment/{assessmentId}")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public List<AssessmentResult> findByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return assessmentResultService.findByAssessmentId(assessmentId);
	}

	@GET
	@Path("/participant/{email}")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public List<AssessmentResult> findByParticipantEmail(
			@PathParam("email") String email,
			@Context SecurityContext securityContext) {
		String caller = securityContext.getUserPrincipal() != null
			? securityContext.getUserPrincipal().getName()
			: null;
		// Participants can only query their own results
		if (securityContext.isUserInRole("psyche-participant")
				&& !email.equalsIgnoreCase(caller)) {
			throw new ForbiddenException("Participants may only query their own results");
		}
		return assessmentResultService.findByParticipantEmail(email);
	}

	@GET
	@Path("/in-progress")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public List<AssessmentResult> findInProgress() {
		return assessmentResultService.findInProgress();
	}

	@PUT
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public AssessmentResult update(@PathParam("id") String id, AssessmentResult result) {
		return assessmentResultService.update(id, result);
	}

	@DELETE
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public boolean delete(@PathParam("id") String id) {
		return assessmentResultService.deleteById(id);
	}
}
