package io.foundry.neuro_profiler.domain.answer_option.web;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.answer_option.client.service.AnswerOptionService;
import io.foundry.neuro_profiler.domain.answer_option.model.AnswerOption;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.Provider;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Provider
@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/answer-option")
public class AnswerOptionRestAPI {

	private final AnswerOptionService answerOptionService;

	@Inject
	public AnswerOptionRestAPI(AnswerOptionService answerOptionService) {
		this.answerOptionService = answerOptionService;
	}

	@Path("/")
	@POST
	public AnswerOption create(AnswerOption answerOption) {
		return answerOptionService.create(answerOption);
	}

	@Path("/{id}")
	@GET
	public AnswerOption findById(@PathParam("id") String id) {
		return answerOptionService.findById(id);
	}

	@Path("/list")
	@POST
	public AnswerOptionResponse findByIds(AnswerOptionRequest request) {
		Map<String, AnswerOption> answerOptionMap = answerOptionService.findByIds(request.ids());
		return new AnswerOptionResponse(answerOptionMap, null, (long) answerOptionMap.size());
	}

	@Path("/search")
	@POST
	public AnswerOptionResponse find(MatchQuery query) {
		List<AnswerOption> answerOptionList = answerOptionService.find(query);
		return new AnswerOptionResponse(null, answerOptionList, (long) answerOptionList.size());
	}

	@Path("/question/{questionId}")
	@GET
	public List<AnswerOption> findByQuestionId(@PathParam("questionId") String questionId) {
		return answerOptionService.findByQuestionId(questionId);
	}

	@Path("/{id}/update")
	@POST
	public AnswerOption update(@PathParam("id") String id, AnswerOption answerOption) {
		return answerOptionService.update(id, answerOption);
	}

	@Path("/{id}/update")
	@PUT
	public AnswerOption update(@PathParam("id") String id, Update update) {
		return answerOptionService.update(id, update);
	}

	@Path("/update")
	@PUT
	public AnswerOptionResponse updateByQuery(AnswerOptionRequest request) {
		long count = answerOptionService.updateByQuery(request.query(), request.update());
		return new AnswerOptionResponse(null, null, count);
	}

	@Path("/{id}")
	@DELETE
	public boolean delete(@PathParam("id") String id) {
		return answerOptionService.delete(id);
	}

	@Path("/delete")
	@DELETE
	public AnswerOptionResponse deleteByQuery(AnswerOptionRequest request) {
		long count = answerOptionService.deleteByQuery(request.query());
		return new AnswerOptionResponse(null, null, count);
	}

	@Path("/delete-by-question/{questionId}")
	@DELETE
	public long deleteByQuestionId(@PathParam("questionId") String questionId) {
		return answerOptionService.deleteByQuestionId(questionId);
	}

	public record AnswerOptionRequest(Collection<String> ids, MatchQuery query, Update update) {}

	public record AnswerOptionResponse(Map<String, AnswerOption> answerOptionMap, List<AnswerOption> answerOptionList, Long count) {}
}
