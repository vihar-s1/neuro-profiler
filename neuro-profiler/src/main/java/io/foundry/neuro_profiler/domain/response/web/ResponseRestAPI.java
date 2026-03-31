package io.foundry.neuro_profiler.domain.response.web;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.response.client.service.ResponseService;
import io.foundry.neuro_profiler.domain.response.model.Response;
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
@Path("/response")
public class ResponseRestAPI {

	private final ResponseService responseService;

	@Inject
	public ResponseRestAPI(ResponseService responseService) {
		this.responseService = responseService;
	}

	@Path("/")
	@POST
	public Response create(Response response) {
		return responseService.create(response);
	}

	@Path("/{id}")
	@GET
	public Response findById(@PathParam("id") String id) {
		return responseService.findById(id);
	}

	@Path("/list")
	@POST
	public ResponseResponse findByIds(ResponseRequest request) {
		Map<String, Response> responseMap = responseService.findByIds(request.ids());
		return new ResponseResponse(responseMap, null, (long) responseMap.size());
	}

	@Path("/search")
	@POST
	public ResponseResponse find(MatchQuery query) {
		List<Response> responseList = responseService.find(query);
		return new ResponseResponse(null, responseList, (long) responseList.size());
	}

	@Path("/result/{resultId}")
	@GET
	public List<Response> findByResultId(@PathParam("resultId") String resultId) {
		return responseService.findByResultId(resultId);
	}

	@Path("/result/{resultId}/question/{questionId}")
	@GET
	public Response findByResultIdAndQuestionId(
			@PathParam("resultId") String resultId,
			@PathParam("questionId") String questionId) {
		return responseService.findByResultIdAndQuestionId(resultId, questionId);
	}

	@Path("/{id}/update")
	@POST
	public Response update(@PathParam("id") String id, Response response) {
		return responseService.update(id, response);
	}

	@Path("/{id}/update")
	@PUT
	public Response update(@PathParam("id") String id, Update update) {
		return responseService.update(id, update);
	}

	@Path("/update")
	@PUT
	public ResponseResponse updateByQuery(ResponseRequest request) {
		long count = responseService.updateByQuery(request.query(), request.update());
		return new ResponseResponse(null, null, count);
	}

	@Path("/{id}")
	@DELETE
	public boolean delete(@PathParam("id") String id) {
		return responseService.delete(id);
	}

	@Path("/delete")
	@DELETE
	public ResponseResponse deleteByQuery(ResponseRequest request) {
		long count = responseService.deleteByQuery(request.query());
		return new ResponseResponse(null, null, count);
	}

	@Path("/delete-by-result/{resultId}")
	@DELETE
	public long deleteByResultId(@PathParam("resultId") String resultId) {
		return responseService.deleteByResultId(resultId);
	}

	public record ResponseRequest(Collection<String> ids, MatchQuery query, Update update) {}

	public record ResponseResponse(Map<String, Response> responseMap, List<Response> responseList, Long count) {}
}
