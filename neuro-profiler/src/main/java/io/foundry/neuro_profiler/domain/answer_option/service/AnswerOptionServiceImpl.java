package io.foundry.neuro_profiler.domain.answer_option.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.answer_option.client.service.AnswerOptionService;
import io.foundry.neuro_profiler.domain.answer_option.model.AnswerOption;
import io.foundry.neuro_profiler.domain.answer_option.repository.AnswerOptionRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Singleton
public class AnswerOptionServiceImpl implements AnswerOptionService {

	private final AnswerOptionRepository repository;

	@Inject
	public AnswerOptionServiceImpl(AnswerOptionRepository repository) {
		this.repository = repository;
	}

	@Override
	public AnswerOption create(AnswerOption answerOption) {
		return repository.insert(answerOption) ? answerOption : null;
	}

	@Override
	public AnswerOption findById(String id) {
		return repository.findById(id);
	}

	@Override
	public Map<String, AnswerOption> findByIds(Collection<String> ids) {
		return repository.findByIds(ids);
	}

	@Override
	public List<AnswerOption> find(MatchQuery query) {
		return repository.find(query);
	}

	@Override
	public List<AnswerOption> findByQuestionId(String questionId) {
		return repository.findByQuestionId(questionId);
	}

	@Override
	public AnswerOption update(String id, AnswerOption answerOption) {
		return repository.findAndReplace(id, answerOption, true);
	}

	@Override
	public AnswerOption update(String id, Update update) {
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
	public long deleteByQuestionId(String questionId) {
		return repository.deleteByQuestionId(questionId);
	}
}
