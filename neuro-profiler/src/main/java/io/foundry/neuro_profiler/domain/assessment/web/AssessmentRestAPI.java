package io.foundry.neuro_profiler.domain.assessment.web;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.assessment.client.service.AssessmentService;
import io.foundry.neuro_profiler.domain.assessment.model.Assessment;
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
@Path("/assessment")
public class AssessmentRestAPI {

    private final AssessmentService assessmentService;

    @Inject
    public AssessmentRestAPI(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @Path("/")
    @POST
    public Assessment create(Assessment assessment) {
        return assessmentService.create(assessment);
    }

    @Path("/{id}")
    @GET
    public Assessment findById(@PathParam("id") String id) {
        return assessmentService.findById(id);
    }

    @Path("/list")
    @POST
    public AssessmentResponse findByIds(AssessmentRequest request) {
         Map<String, Assessment> assessmentMap = assessmentService.findByIds(request.ids());
         return new AssessmentResponse(assessmentMap, null, (long) assessmentMap.size());
    }

    @Path("/search")
    @POST
    public AssessmentResponse find(MatchQuery query) {
        List<Assessment> assessmentList = assessmentService.find(query);
        return new AssessmentResponse(null, assessmentList, (long) assessmentList.size());
    }

    @Path("/{id}/update")
    @POST
    public Assessment update(@PathParam("id") String id, Assessment assessment) {
        return assessmentService.update(id, assessment);
    }

    @Path("/{id}/update")
    @PUT
    public Assessment update(@PathParam("id") String id, Update update) {
        return assessmentService.update(id, update);
    }

    @Path("/update")
    @PUT
    public AssessmentResponse updateByQuery(AssessmentRequest request) {
        long count = assessmentService.updateByQuery(request.query(), request.update());
        return new AssessmentResponse(null, null, count);
    }

    @Path("/{id}")
    @DELETE
    public boolean delete(String id) {
        return assessmentService.delete(id);
    }

    @Path("/delete")
    @DELETE
    public AssessmentResponse deleteByQuery(AssessmentRequest request) {
        long count = assessmentService.deleteByQuery(request.query());
        return new AssessmentResponse(null, null, count);
    }

    public record AssessmentRequest(Collection<String> ids, MatchQuery query, Update update) {}

    public record AssessmentResponse(Map<String, Assessment> assessmentMap, List<Assessment> assessmentList, Long count) {}
}
