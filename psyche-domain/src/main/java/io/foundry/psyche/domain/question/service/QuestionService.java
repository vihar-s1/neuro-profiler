package io.foundry.psyche.domain.question.service;

import io.foundry.psyche.domain.question.model.Question;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class QuestionService implements PanacheRepositoryBase<Question, String> {

	@Transactional
	public Question create(Question question) {
		persist(question);
		return question;
	}

	@Transactional
	public Question update(String id, Question question) {
		question.setId(id);
		return getEntityManager().merge(question);
	}

	public List<Question> findByAssessmentId(String assessmentId) {
		return find("assessmentId = ?1 order by `order` asc", assessmentId).list();
	}

	@Transactional
	public long deleteByAssessmentId(String assessmentId) {
		return delete("assessmentId", assessmentId);
	}
}
