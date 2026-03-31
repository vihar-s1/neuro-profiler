package io.foundry.neuro_profiler.domain.question.client.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.question.model.Question;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface QuestionService {

	Question create(Question question);

	Question findById(String id);

	Map<String, Question> findByIds(Collection<String> ids);

	List<Question> find(MatchQuery query);

	List<Question> findByAssessmentId(String assessmentId);

	Question update(String id, Question question);

	Question update(String id, Update update);

	long updateByQuery(MatchQuery query, Update update);

	boolean delete(String id);

	long deleteByQuery(MatchQuery query);

	long deleteByAssessmentId(String assessmentId);
}
