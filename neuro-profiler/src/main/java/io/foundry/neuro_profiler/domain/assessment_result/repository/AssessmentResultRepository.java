package io.foundry.neuro_profiler.domain.assessment_result.repository;

import io.foundry.neuro_profiler.core.db.postgres.PgTable;
import io.foundry.neuro_profiler.core.db.postgres.PgTableFactory;
import io.foundry.neuro_profiler.core.infra.filter.Filter;
import io.foundry.neuro_profiler.core.infra.filter.FilterBuilder;
import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.repository.Repository;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.assessment_result.model.AssessmentResult;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Map;

@Singleton
public class AssessmentResultRepository implements Repository<AssessmentResult, String> {

	private final PgTable<AssessmentResult, String> table;

	@Inject
	public AssessmentResultRepository(PgTableFactory tableFactory) {
		this.table = tableFactory.getOrCreate(AssessmentResult.class, String.class);
	}

	@Override
	public boolean insert(AssessmentResult assessmentResult) {
		return table.insertOne(assessmentResult) != null;
	}

	@Override
	public AssessmentResult findAndReplace(String id, AssessmentResult assessmentResult) {
		return findAndReplace(id, assessmentResult, true);
	}

	@Override
	public AssessmentResult findAndReplace(String id, AssessmentResult assessmentResult, boolean returnUpdated) {
		var transaction = this.table.beginTransaction();
		try {
			if (!deleteOne(id)) {
				throw new RuntimeException("AssessmentResult not found with id: " + id);
			}
			this.table.insertOne(assessmentResult);
			this.table.commitTransaction(transaction);
		} catch (Throwable th) {
			this.table.rollbackTransaction(transaction);
			throw th;
		}
		return returnUpdated ? assessmentResult : null;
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
	public AssessmentResult findById(String id) {
		return this.table.findById(id);
	}

	@Override
	public Map<String, AssessmentResult> findByIds(java.util.Collection<String> ids) {
		List<AssessmentResult> results = this.table.findByQuery(new MatchQuery().withFilter(IDFilter(ids)));
		return results.stream()
			.collect(java.util.stream.Collectors.toMap(AssessmentResult::getId, r -> r));
	}

	@Override
	public List<AssessmentResult> find(MatchQuery query) {
		return this.table.findByQuery(query);
	}

	/**
	 * Find all assessment results for a specific assessment
	 */
	public List<AssessmentResult> findByAssessmentId(String assessmentId) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(AssessmentResult.ASSESSMENT_ID, assessmentId));
		return this.table.findByQuery(query);
	}

	/**
	 * Find all assessment results for a specific participant (by email)
	 */
	public List<AssessmentResult> findByParticipantEmail(String email) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(AssessmentResult.PARTICIPANT_EMAIL, email));
		return this.table.findByQuery(query);
	}

	/**
	 * Find all in-progress assessments
	 */
	public List<AssessmentResult> findInProgress() {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(AssessmentResult.STATUS, AssessmentResult.ResultStatus.IN_PROGRESS.name()));
		return this.table.findByQuery(query);
	}

	private Filter IDFilter(java.util.Collection<String> ids) {
		return FilterBuilder.in(BaseModel.ID, ids);
	}
}
