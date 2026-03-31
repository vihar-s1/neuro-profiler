package io.foundry.neuro_profiler.domain.answer_option.client.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.answer_option.model.AnswerOption;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface AnswerOptionService {

	AnswerOption create(AnswerOption answerOption);

	AnswerOption findById(String id);

	Map<String, AnswerOption> findByIds(Collection<String> ids);

	List<AnswerOption> find(MatchQuery query);

	List<AnswerOption> findByQuestionId(String questionId);

	AnswerOption update(String id, AnswerOption answerOption);

	AnswerOption update(String id, Update update);

	long updateByQuery(MatchQuery query, Update update);

	boolean delete(String id);

	long deleteByQuery(MatchQuery query);

	long deleteByQuestionId(String questionId);
}
