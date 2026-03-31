package io.foundry.neuro_profiler.domain.question.repository;

import io.foundry.neuro_profiler.core.db.postgres.PgTable;
import io.foundry.neuro_profiler.core.db.postgres.PgTableFactory;
import io.foundry.neuro_profiler.core.infra.filter.Filter;
import io.foundry.neuro_profiler.core.infra.filter.FilterBuilder;
import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.repository.Repository;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.question.model.Question;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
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
	public Question findAndReplace(String id, Question question, boolean returnUpdated) {
		var transaction = this.table.beginTransaction();
		try {
			if (!deleteOne(id)) {
				throw new RuntimeException("Question not found with id: " + id);
			}
			this.table.insertOne(question);
			this.table.commitTransaction(transaction);
		} catch (Throwable th) {
			this.table.rollbackTransaction(transaction);
			throw th;
		}
		return returnUpdated ? question : null;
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
		io.foundry.neuro_profiler.core.infra.query.Sort sort = new io.foundry.neuro_profiler.core.infra.query.Sort();
		sort.setField(Question.ORDER);
		sort.setOrder(io.foundry.neuro_profiler.core.infra.query.Sort.Order.ASC);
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
