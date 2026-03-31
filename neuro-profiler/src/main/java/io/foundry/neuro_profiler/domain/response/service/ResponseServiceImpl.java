package io.foundry.neuro_profiler.domain.response.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.response.client.service.ResponseService;
import io.foundry.neuro_profiler.domain.response.model.Response;
import io.foundry.neuro_profiler.domain.response.repository.ResponseRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Singleton
public class ResponseServiceImpl implements ResponseService {

	private final ResponseRepository repository;

	@Inject
	public ResponseServiceImpl(ResponseRepository repository) {
		this.repository = repository;
	}

	@Override
	public Response create(Response response) {
		return repository.insert(response) ? response : null;
	}

	@Override
	public Response findById(String id) {
		return repository.findById(id);
	}

	@Override
	public Map<String, Response> findByIds(Collection<String> ids) {
		return repository.findByIds(ids);
	}

	@Override
	public List<Response> find(MatchQuery query) {
		return repository.find(query);
	}

	@Override
	public List<Response> findByResultId(String resultId) {
		return repository.findByResultId(resultId);
	}

	@Override
	public Response findByResultIdAndQuestionId(String resultId, String questionId) {
		return repository.findByResultIdAndQuestionId(resultId, questionId);
	}

	@Override
	public Response update(String id, Response response) {
		return repository.findAndReplace(id, response, true);
	}

	@Override
	public Response update(String id, Update update) {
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
	public long deleteByResultId(String resultId) {
		return repository.deleteByResultId(resultId);
	}
}
