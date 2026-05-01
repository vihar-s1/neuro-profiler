package io.foundry.psyche.domain.assessment_result.client.service;

import io.foundry.psyche.core.infra.query.MatchQuery;
import io.foundry.psyche.core.infra.update.Update;
import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface AssessmentResultService {

	AssessmentResult create(AssessmentResult assessmentResult);

	AssessmentResult findById(String id);

	Map<String, AssessmentResult> findByIds(Collection<String> ids);

	List<AssessmentResult> find(MatchQuery query);

	List<AssessmentResult> findByAssessmentId(String assessmentId);

	List<AssessmentResult> findByParticipantEmail(String email);

	List<AssessmentResult> findInProgress();

	AssessmentResult update(String id, AssessmentResult assessmentResult);

	AssessmentResult update(String id, Update update);

	long updateByQuery(MatchQuery query, Update update);

	boolean delete(String id);

	long deleteByQuery(MatchQuery query);
}
