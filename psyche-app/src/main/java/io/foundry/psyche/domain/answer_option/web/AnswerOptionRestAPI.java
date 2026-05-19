package io.foundry.psyche.domain.answer_option.web;

import io.foundry.psyche.domain.answer_option.model.AnswerOption;
import io.foundry.psyche.domain.answer_option.service.AnswerOptionService;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/answer-option")
public class AnswerOptionRestAPI {

	@Inject AnswerOptionService answerOptionService;

	@POST
	@RolesAllowed("psyche-admin")
	public AnswerOption create(AnswerOption answerOption) {
		return answerOptionService.create(answerOption);
	}

	@GET
	@Path("/{id}")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public AnswerOption findById(@PathParam("id") String id) {
		return answerOptionService.findById(id);
	}

	@GET
	@Path("/question/{questionId}")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public List<AnswerOption> findByQuestionId(@PathParam("questionId") String questionId) {
		return answerOptionService.findByQuestionId(questionId);
	}

	@PUT
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public AnswerOption update(@PathParam("id") String id, AnswerOption answerOption) {
		return answerOptionService.update(id, answerOption);
	}

	@DELETE
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public boolean delete(@PathParam("id") String id) {
		return answerOptionService.deleteById(id);
	}

	@DELETE
	@Path("/question/{questionId}")
	@RolesAllowed("psyche-admin")
	public long deleteByQuestionId(@PathParam("questionId") String questionId) {
		return answerOptionService.deleteByQuestionId(questionId);
	}
}
