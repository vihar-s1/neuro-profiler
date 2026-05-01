package io.foundry.psyche.domain.assessment.repository;

import io.foundry.psyche.core.db.postgres.PgTable;
import io.foundry.psyche.core.db.postgres.PgTableFactory;
import io.foundry.psyche.core.infra.filter.Filter;
import io.foundry.psyche.core.infra.filter.FilterBuilder;
import io.foundry.psyche.core.infra.models.BaseModel;
import io.foundry.psyche.core.infra.query.MatchQuery;
import io.foundry.psyche.core.infra.repository.Repository;
import io.foundry.psyche.core.infra.update.Update;
import io.foundry.psyche.core.infra.utils.CollectionUtils;
import io.foundry.psyche.domain.assessment.model.Assessment;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Singleton
public class AssessmentRepository implements Repository<Assessment, String> {

	private final PgTable<Assessment, String> table;

	@Inject
	public AssessmentRepository(PgTableFactory tableFactory) {
		this.table = tableFactory.getOrCreate(Assessment.class, String.class);
	}


	@Override
	public boolean insert(Assessment assessment) {
		return table.insertOne(assessment) != null;
	}

	@Override
	public Assessment findAndReplace(String id, Assessment assessment) {
		return findAndReplace(id, assessment, true);
	}

	@Override
	@Transactional
	public Assessment findAndReplace(String id, Assessment assessment, boolean returnUpdated) {
		assessment.setId(id);
		Assessment merged = this.table.mergeOne(assessment);
		return returnUpdated ? merged : null;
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
	public Assessment findById(String id) {
		return this.table.findById(id);
	}

	@Override
	public Map<String, Assessment> findByIds(Collection<String> ids) {
		List<Assessment> assessmentList = this.table.findByQuery(new MatchQuery().withFilter(IDFilter(ids)));
		return CollectionUtils.transformToMap(assessmentList, Assessment::getId);
	}

	@Override
	public List<Assessment> find(MatchQuery query) {
		return this.table.findByQuery(query);
	}

	private Filter IDFilter(Collection<String> ids) {
		return FilterBuilder.in(BaseModel.ID, ids);
	}
}
