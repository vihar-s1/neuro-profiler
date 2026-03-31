package io.foundry.neuro_profiler.domain.response.repository;

import io.foundry.neuro_profiler.core.db.postgres.PgTable;
import io.foundry.neuro_profiler.core.db.postgres.PgTableFactory;
import io.foundry.neuro_profiler.core.infra.filter.Filter;
import io.foundry.neuro_profiler.core.infra.filter.FilterBuilder;
import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.repository.Repository;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.response.model.Response;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Map;

@Singleton
public class ResponseRepository implements Repository<Response, String> {

	private final PgTable<Response, String> table;

	@Inject
	public ResponseRepository(PgTableFactory tableFactory) {
		this.table = tableFactory.getOrCreate(Response.class, String.class);
	}

	@Override
	public boolean insert(Response response) {
		return table.insertOne(response) != null;
	}

	@Override
	public Response findAndReplace(String id, Response response) {
		return findAndReplace(id, response, true);
	}

	@Override
	public Response findAndReplace(String id, Response response, boolean returnUpdated) {
		var transaction = this.table.beginTransaction();
		try {
			if (!deleteOne(id)) {
				throw new RuntimeException("Response not found with id: " + id);
			}
			this.table.insertOne(response);
			this.table.commitTransaction(transaction);
		} catch (Throwable th) {
			this.table.rollbackTransaction(transaction);
			throw th;
		}
		return returnUpdated ? response : null;
	}

	@Override
	public boolean updateOne(String id, Update update) {
		return this.table.updateOne(id, update);
	}

	@Override
	public long updateMany(MatchQuery query, Update update) {
		return this.table.updateMany(query, update);
	}

	@Override
	public boolean deleteOne(String id) {
		return this.table.deleteOne(id);
	}

	@Override
	public long deleteMany(MatchQuery query) {
		return this.table.deleteMany(query);
	}

	@Override
	public long count(MatchQuery query) {
		return this.table.count(query);
	}

	@Override
	public Response findById(String id) {
		return this.table.findById(id);
	}

	@Override
	public Map<String, Response> findByIds(java.util.Collection<String> ids) {
		List<Response> responses = this.table.findByQuery(new MatchQuery().withFilter(IDFilter(ids)));
		return responses.stream()
			.collect(java.util.stream.Collectors.toMap(Response::getId, r -> r));
	}

	@Override
	public List<Response> find(MatchQuery query) {
		return this.table.findByQuery(query);
	}

	/**
	 * Find all responses for a specific assessment result
	 */
	public List<Response> findByResultId(String resultId) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(Response.RESULT_ID, resultId));
		return this.table.findByQuery(query);
	}

	/**
	 * Find a specific response for a question within a result
	 */
	public Response findByResultIdAndQuestionId(String resultId, String questionId) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.and(
				FilterBuilder.equals(Response.RESULT_ID, resultId),
				FilterBuilder.equals(Response.QUESTION_ID, questionId)
			));
		List<Response> responses = this.table.findByQuery(query);
		return responses.isEmpty() ? null : responses.get(0);
	}

	/**
	 * Delete all responses for a specific assessment result
	 */
	public long deleteByResultId(String resultId) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(Response.RESULT_ID, resultId));
		return this.table.deleteMany(query);
	}

	private Filter IDFilter(java.util.Collection<String> ids) {
		return FilterBuilder.in(BaseModel.ID, ids);
	}
}
