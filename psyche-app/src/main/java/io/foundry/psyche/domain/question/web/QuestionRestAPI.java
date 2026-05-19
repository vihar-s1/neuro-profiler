package io.foundry.psyche.domain.question.web;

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
@Path("/question")
public class QuestionRestAPI {

	@Inject QuestionService questionService;

	@POST
	@RolesAllowed("psyche-admin")
	public Question create(Question question) {
		return questionService.create(question);
	}

	@GET
	@Path("/{id}")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public Question findById(@PathParam("id") String id) {
		return questionService.findById(id);
	}

	@GET
	@Path("/assessment/{assessmentId}")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public List<Question> findByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return questionService.findByAssessmentId(assessmentId);
	}

	@PUT
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public Question update(@PathParam("id") String id, Question question) {
		return questionService.update(id, question);
	}

	@DELETE
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public boolean delete(@PathParam("id") String id) {
		return questionService.deleteById(id);
	}

	@DELETE
	@Path("/assessment/{assessmentId}")
	@RolesAllowed("psyche-admin")
	public long deleteByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return questionService.deleteByAssessmentId(assessmentId);
	}
}
