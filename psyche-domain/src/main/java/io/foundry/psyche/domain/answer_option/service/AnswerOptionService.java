package io.foundry.psyche.domain.answer_option.service;

import io.foundry.psyche.domain.answer_option.model.AnswerOption;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class AnswerOptionService implements PanacheRepositoryBase<AnswerOption, String> {

	@Transactional
	public AnswerOption create(AnswerOption answerOption) {
		persist(answerOption);
		return answerOption;
	}

	@Transactional
	public AnswerOption update(String id, AnswerOption answerOption) {
		answerOption.setId(id);
		return getEntityManager().merge(answerOption);
	}

	public List<AnswerOption> findByQuestionId(String questionId) {
		return find("questionId = ?1 order by `order` asc", questionId).list();
	}

	@Transactional
	public long deleteByQuestionId(String questionId) {
		return delete("questionId", questionId);
	}
}
