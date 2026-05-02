package io.foundry.psyche.domain.assessment.service;

import io.foundry.psyche.domain.assessment.model.Assessment;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class AssessmentService implements PanacheRepositoryBase<Assessment, String> {

	@Transactional
	public Assessment create(Assessment assessment) {
		persist(assessment);
		return assessment;
	}

	@Transactional
	public Assessment update(String id, Assessment assessment) {
		assessment.setId(id);
		return getEntityManager().merge(assessment);
	}

	public List<Assessment> listActive() {
		return find("isActive", true).list();
	}
}
