package io.foundry.neuro_profiler.domain.assessment_result.web;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.assessment_result.client.service.AssessmentResultService;
import io.foundry.neuro_profiler.domain.assessment_result.model.AssessmentResult;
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
@Path("/assessment-result")
public class AssessmentResultRestAPI {

	private final AssessmentResultService assessmentResultService;

	@Inject
	public AssessmentResultRestAPI(AssessmentResultService assessmentResultService) {
		this.assessmentResultService = assessmentResultService;
	}

	@Path("/")
	@POST
	public AssessmentResult create(AssessmentResult assessmentResult) {
		return assessmentResultService.create(assessmentResult);
	}

	@Path("/{id}")
	@GET
	public AssessmentResult findById(@PathParam("id") String id) {
		return assessmentResultService.findById(id);
	}

	@Path("/list")
	@POST
	public AssessmentResultResponse findByIds(AssessmentResultRequest request) {
		Map<String, AssessmentResult> assessmentResultMap = assessmentResultService.findByIds(request.ids());
		return new AssessmentResultResponse(assessmentResultMap, null, (long) assessmentResultMap.size());
	}

	@Path("/search")
	@POST
	public AssessmentResultResponse find(MatchQuery query) {
		List<AssessmentResult> assessmentResultList = assessmentResultService.find(query);
		return new AssessmentResultResponse(null, assessmentResultList, (long) assessmentResultList.size());
	}

	@Path("/assessment/{assessmentId}")
	@GET
	public List<AssessmentResult> findByAssessmentId(@PathParam("assessmentId") String assessmentId) {
		return assessmentResultService.findByAssessmentId(assessmentId);
	}

	@Path("/participant/{email}")
	@GET
	public List<AssessmentResult> findByParticipantEmail(@PathParam("email") String email) {
		return assessmentResultService.findByParticipantEmail(email);
	}

	@Path("/in-progress")
	@GET
	public List<AssessmentResult> findInProgress() {
		return assessmentResultService.findInProgress();
	}

	@Path("/{id}/update")
	@POST
	public AssessmentResult update(@PathParam("id") String id, AssessmentResult assessmentResult) {
		return assessmentResultService.update(id, assessmentResult);
	}

	@Path("/{id}/update")
	@PUT
	public AssessmentResult update(@PathParam("id") String id, Update update) {
		return assessmentResultService.update(id, update);
	}

	@Path("/update")
	@PUT
	public AssessmentResultResponse updateByQuery(AssessmentResultRequest request) {
		long count = assessmentResultService.updateByQuery(request.query(), request.update());
		return new AssessmentResultResponse(null, null, count);
	}

	@Path("/{id}")
	@DELETE
	public boolean delete(@PathParam("id") String id) {
		return assessmentResultService.delete(id);
	}

	@Path("/delete")
	@DELETE
	public AssessmentResultResponse deleteByQuery(AssessmentResultRequest request) {
		long count = assessmentResultService.deleteByQuery(request.query());
		return new AssessmentResultResponse(null, null, count);
	}

	public record AssessmentResultRequest(Collection<String> ids, MatchQuery query, Update update) {}

	public record AssessmentResultResponse(Map<String, AssessmentResult> assessmentResultMap, List<AssessmentResult> assessmentResultList, Long count) {}
}
