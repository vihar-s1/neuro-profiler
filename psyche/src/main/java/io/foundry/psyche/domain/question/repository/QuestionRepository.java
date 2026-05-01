package io.foundry.psyche.domain.question.repository;

import io.foundry.psyche.core.db.postgres.PgTable;
import io.foundry.psyche.core.db.postgres.PgTableFactory;
import io.foundry.psyche.core.infra.filter.Filter;
import io.foundry.psyche.core.infra.filter.FilterBuilder;
import io.foundry.psyche.core.infra.models.BaseModel;
import io.foundry.psyche.core.infra.query.MatchQuery;
import io.foundry.psyche.core.infra.repository.Repository;
import io.foundry.psyche.core.infra.update.Update;
import io.foundry.psyche.domain.question.model.Question;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;

@Singleton
public class QuestionRepository implements Repository<Question, String> {

	private final PgTable<Question, String> table;

	@Inject
	public QuestionRepository(PgTableFactory tableFactory) {
		this.table = tableFactory.getOrCreate(Question.class, String.class);
	}

	@Override
	public boolean insert(Question question) {
		return table.insertOne(question) != null;
	}

	@Override
	public Question findAndReplace(String id, Question question) {
		return findAndReplace(id, question, true);
	}

	@Override
	@Transactional
	public Question findAndReplace(String id, Question question, boolean returnUpdated) {
		question.setId(id);
		Question merged = this.table.mergeOne(question);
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
	public Question findById(String id) {
		return this.table.findById(id);
	}

	@Override
	public Map<String, Question> findByIds(java.util.Collection<String> ids) {
		List<Question> questions = this.table.findByQuery(new MatchQuery().withFilter(IDFilter(ids)));
		return questions.stream()
			.collect(java.util.stream.Collectors.toMap(Question::getId, q -> q));
	}

	@Override
	public List<Question> find(MatchQuery query) {
		return this.table.findByQuery(query);
	}

	/**
	 * Find all questions for a specific assessment, ordered by question order
	 */
	public List<Question> findByAssessmentId(String assessmentId) {
		io.foundry.psyche.core.infra.query.Sort sort = new io.foundry.psyche.core.infra.query.Sort();
		sort.setField(Question.ORDER);
		sort.setOrder(io.foundry.psyche.core.infra.query.Sort.Order.ASC);
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(Question.ASSESSMENT_ID, assessmentId))
			.withSorts(List.of(sort));
		return this.table.findByQuery(query);
	}

	/**
	 * Delete all questions for a specific assessment
	 */
	public long deleteByAssessmentId(String assessmentId) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(Question.ASSESSMENT_ID, assessmentId));
		return this.table.deleteMany(query);
	}

	private Filter IDFilter(java.util.Collection<String> ids) {
		return FilterBuilder.in(BaseModel.ID, ids);
	}
}
