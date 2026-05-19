package io.foundry.psyche.domain.assessment.web;

import io.foundry.psyche.domain.assessment.model.Assessment;
import io.foundry.psyche.domain.assessment.service.AssessmentService;
import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.assessment_result.service.AssessmentResultService;
import io.foundry.psyche.domain.question.model.Question;
import io.foundry.psyche.domain.question.service.QuestionService;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/assessment")
public class AssessmentRestAPI {

	@Inject AssessmentService assessmentService;
	@Inject QuestionService questionService;
	@Inject AssessmentResultService assessmentResultService;

	@POST
	@RolesAllowed("psyche-admin")
	public Assessment create(Assessment assessment) {
		return assessmentService.create(assessment);
	}

	@GET
	@Path("/{id}")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public Assessment findById(@PathParam("id") String id) {
		return assessmentService.findById(id);
	}

	@GET
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public List<Assessment> listAll() {
		return assessmentService.listAll();
	}

	@GET
	@Path("/active")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public List<Assessment> listActive() {
		return assessmentService.listActive();
	}

	@GET
	@Path("/{id}/with-questions")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public AssessmentWithQuestions findByIdWithQuestions(@PathParam("id") String id) {
		Assessment assessment = assessmentService.findById(id);
		if (assessment == null) throw new NotFoundException("Assessment not found: " + id);
		return new AssessmentWithQuestions(assessment, questionService.findByAssessmentId(id));
	}

	@GET
	@Path("/{id}/results")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public List<AssessmentResult> getResults(@PathParam("id") String id) {
		return assessmentResultService.findByAssessmentId(id);
	}

	@PUT
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public Assessment update(@PathParam("id") String id, Assessment assessment) {
		return assessmentService.update(id, assessment);
	}

	@DELETE
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public boolean delete(@PathParam("id") String id) {
		return assessmentService.deleteById(id);
	}

	public record AssessmentWithQuestions(Assessment assessment, List<Question> questions) {}
}
