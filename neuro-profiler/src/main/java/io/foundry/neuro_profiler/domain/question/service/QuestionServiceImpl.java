package io.foundry.neuro_profiler.domain.question.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.question.client.service.QuestionService;
import io.foundry.neuro_profiler.domain.question.model.Question;
import io.foundry.neuro_profiler.domain.question.repository.QuestionRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Singleton
public class QuestionServiceImpl implements QuestionService {

	private final QuestionRepository repository;

	@Inject
	public QuestionServiceImpl(QuestionRepository repository) {
		this.repository = repository;
	}

	@Override
	public Question create(Question question) {
		return repository.insert(question) ? question : null;
	}

	@Override
	public Question findById(String id) {
		return repository.findById(id);
	}

	@Override
	public Map<String, Question> findByIds(Collection<String> ids) {
		return repository.findByIds(ids);
	}

	@Override
	public List<Question> find(MatchQuery query) {
		return repository.find(query);
	}

	@Override
	public List<Question> findByAssessmentId(String assessmentId) {
		return repository.findByAssessmentId(assessmentId);
	}

	@Override
	public Question update(String id, Question question) {
		return repository.findAndReplace(id, question, true);
	}

	@Override
	public Question update(String id, Update update) {
		if (repository.updateOne(id, update)) {
			return repository.findById(id);
		}
		return null;
	}

	@Override
	public long updateByQuery(MatchQuery query, Update update) {
		return repository.updateMany(query, update);
	}

	@Override
	public boolean delete(String id) {
		return repository.deleteOne(id);
	}

	@Override
	public long deleteByQuery(MatchQuery query) {
		return repository.deleteMany(query);
	}

	@Override
	public long deleteByAssessmentId(String assessmentId) {
		return repository.deleteByAssessmentId(assessmentId);
	}
}
