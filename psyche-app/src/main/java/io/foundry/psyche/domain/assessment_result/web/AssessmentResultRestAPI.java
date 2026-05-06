package io.foundry.psyche.domain.assessment_result.web;

import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.assessment_result.service.AssessmentResultService;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/assessment-result")
public class AssessmentResultRestAPI {

	@Inject AssessmentResultService assessmentResultService;

	@POST
	public AssessmentResult create(AssessmentResult result) {
		return assessmentResultService.create(result);
	}

	@GET
	@Path("/{id}")
	public AssessmentResult findById(@PathParam("id") String id) {
		return assessmentResultService.findById(id);
	}

	@GET
	@Path("/assessment/{assessmentId}")
	public List<AssessmentResult> findByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return assessmentResultService.findByAssessmentId(assessmentId);
	}

	@GET
	@Path("/participant/{email}")
	public List<AssessmentResult> findByParticipantEmail(@PathParam("email") String email) {
		return assessmentResultService.findByParticipantEmail(email);
	}

	@GET
	@Path("/in-progress")
	public List<AssessmentResult> findInProgress() {
		return assessmentResultService.findInProgress();
	}

	@PUT
	@Path("/{id}")
	public AssessmentResult update(@PathParam("id") String id, AssessmentResult result) {
		return assessmentResultService.update(id, result);
	}

	@DELETE
	@Path("/{id}")
	public boolean delete(@PathParam("id") String id) {
		return assessmentResultService.deleteById(id);
	}
}
