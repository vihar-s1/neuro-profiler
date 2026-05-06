package io.foundry.psyche.domain.assessment_result.service;

import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class AssessmentResultService implements PanacheRepositoryBase<AssessmentResult, String> {

	@Transactional
	public AssessmentResult create(AssessmentResult result) {
		persist(result);
		return result;
	}

	@Transactional
	public AssessmentResult update(String id, AssessmentResult result) {
		result.setId(id);
		return getEntityManager().merge(result);
	}

	public List<AssessmentResult> findByAssessmentId(String assessmentId) {
		return find("assessmentId", assessmentId).list();
	}

	public List<AssessmentResult> findByParticipantEmail(String email) {
		return find("participantEmail", email).list();
	}

	public List<AssessmentResult> findInProgress() {
		return find("status", AssessmentResult.ResultStatus.IN_PROGRESS.name()).list();
	}
}
