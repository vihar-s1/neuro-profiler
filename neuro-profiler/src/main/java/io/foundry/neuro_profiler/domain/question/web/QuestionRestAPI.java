package io.foundry.neuro_profiler.domain.question.web;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.question.client.service.QuestionService;
import io.foundry.neuro_profiler.domain.question.model.Question;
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
@Path("/question")
public class QuestionRestAPI {

	private final QuestionService questionService;

	@Inject
	public QuestionRestAPI(QuestionService questionService) {
		this.questionService = questionService;
	}

	@Path("/")
	@POST
	public Question create(Question question) {
		return questionService.create(question);
	}

	@Path("/{id}")
	@GET
	public Question findById(@PathParam("id") String id) {
		return questionService.findById(id);
	}

	@Path("/list")
	@POST
	public QuestionResponse findByIds(QuestionRequest request) {
		Map<String, Question> questionMap = questionService.findByIds(request.ids());
		return new QuestionResponse(questionMap, null, (long) questionMap.size());
	}

	@Path("/search")
	@POST
	public QuestionResponse find(MatchQuery query) {
		List<Question> questionList = questionService.find(query);
		return new QuestionResponse(null, questionList, (long) questionList.size());
	}

	@Path("/assessment/{assessmentId}")
	@GET
	public List<Question> findByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return questionService.findByAssessmentId(assessmentId);
	}

	@Path("/{id}/update")
	@POST
	public Question update(@PathParam("id") String id, Question question) {
		return questionService.update(id, question);
	}

	@Path("/{id}/update")
	@PUT
	public Question update(@PathParam("id") String id, Update update) {
		return questionService.update(id, update);
	}

	@Path("/update")
	@PUT
	public QuestionResponse updateByQuery(QuestionRequest request) {
		long count = questionService.updateByQuery(request.query(), request.update());
		return new QuestionResponse(null, null, count);
	}

	@Path("/{id}")
	@DELETE
	public boolean delete(@PathParam("id") String id) {
		return questionService.delete(id);
	}

	@Path("/delete")
	@DELETE
	public QuestionResponse deleteByQuery(QuestionRequest request) {
		long count = questionService.deleteByQuery(request.query());
		return new QuestionResponse(null, null, count);
	}

	@Path("/delete-by-assessment/{assessmentId}")
	@DELETE
	public long deleteByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return questionService.deleteByAssessmentId(assessmentId);
	}

	public record QuestionRequest(Collection<String> ids, MatchQuery query, Update update) {}

	public record QuestionResponse(Map<String, Question> questionMap, List<Question> questionList, Long count) {}
}
