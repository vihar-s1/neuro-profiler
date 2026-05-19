package io.foundry.psyche.domain.response.web;

import io.foundry.psyche.domain.response.model.Response;
import io.foundry.psyche.domain.response.service.ResponseService;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/response")
public class ResponseRestAPI {

	@Inject ResponseService responseService;

	@POST
	@RolesAllowed("psyche-admin")
	public Response create(Response response) {
		return responseService.create(response);
	}

	@GET
	@Path("/{id}")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public Response findById(@PathParam("id") String id) {
		return responseService.findById(id);
	}

	@GET
	@Path("/result/{resultId}")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public List<Response> findByResultId(@PathParam("resultId") String resultId) {
		return responseService.findByResultId(resultId);
	}

	@GET
	@Path("/result/{resultId}/question/{questionId}")
	@RolesAllowed({"psyche-admin", "psyche-clinician"})
	public Response findByResultIdAndQuestionId(
			@PathParam("resultId") String resultId,
			@PathParam("questionId") String questionId) {
		return responseService.findByResultIdAndQuestionId(resultId, questionId);
	}

	@PUT
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public Response update(@PathParam("id") String id, Response response) {
		return responseService.update(id, response);
	}

	@DELETE
	@Path("/{id}")
	@RolesAllowed("psyche-admin")
	public boolean delete(@PathParam("id") String id) {
		return responseService.deleteById(id);
	}

	@DELETE
	@Path("/result/{resultId}")
	@RolesAllowed("psyche-admin")
	public long deleteByResultId(@PathParam("resultId") String resultId) {
		return responseService.deleteByResultId(resultId);
	}
}
