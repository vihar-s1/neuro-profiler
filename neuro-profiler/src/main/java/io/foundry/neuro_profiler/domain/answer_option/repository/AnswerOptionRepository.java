package io.foundry.neuro_profiler.domain.answer_option.repository;

import io.foundry.neuro_profiler.core.db.postgres.PgTable;
import io.foundry.neuro_profiler.core.db.postgres.PgTableFactory;
import io.foundry.neuro_profiler.core.infra.filter.Filter;
import io.foundry.neuro_profiler.core.infra.filter.FilterBuilder;
import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.repository.Repository;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.answer_option.model.AnswerOption;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Map;

@Singleton
public class AnswerOptionRepository implements Repository<AnswerOption, String> {

	private final PgTable<AnswerOption, String> table;

	@Inject
	public AnswerOptionRepository(PgTableFactory tableFactory) {
		this.table = tableFactory.getOrCreate(AnswerOption.class, String.class);
	}

	@Override
	public boolean insert(AnswerOption answerOption) {
		return table.insertOne(answerOption) != null;
	}

	@Override
	public AnswerOption findAndReplace(String id, AnswerOption answerOption) {
		return findAndReplace(id, answerOption, true);
	}

	@Override
	public AnswerOption findAndReplace(String id, AnswerOption answerOption, boolean returnUpdated) {
		var transaction = this.table.beginTransaction();
		try {
			if (!deleteOne(id)) {
				throw new RuntimeException("AnswerOption not found with id: " + id);
			}
			this.table.insertOne(answerOption);
			this.table.commitTransaction(transaction);
		} catch (Throwable th) {
			this.table.rollbackTransaction(transaction);
			throw th;
		}
		return returnUpdated ? answerOption : null;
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
	public AnswerOption findById(String id) {
		return this.table.findById(id);
	}

	@Override
	public Map<String, AnswerOption> findByIds(java.util.Collection<String> ids) {
		List<AnswerOption> options = this.table.findByQuery(new MatchQuery().withFilter(IDFilter(ids)));
		return options.stream()
			.collect(java.util.stream.Collectors.toMap(AnswerOption::getId, o -> o));
	}

	@Override
	public List<AnswerOption> find(MatchQuery query) {
		return this.table.findByQuery(query);
	}

	/**
	 * Find all answer options for a specific question, ordered by option order
	 */
	public List<AnswerOption> findByQuestionId(String questionId) {
		io.foundry.neuro_profiler.core.infra.query.Sort sort = new io.foundry.neuro_profiler.core.infra.query.Sort();
		sort.setField(AnswerOption.ORDER);
		sort.setOrder(io.foundry.neuro_profiler.core.infra.query.Sort.Order.ASC);
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(AnswerOption.QUESTION_ID, questionId))
			.withSorts(List.of(sort));
		return this.table.findByQuery(query);
	}

	/**
	 * Delete all answer options for a specific question
	 */
	public long deleteByQuestionId(String questionId) {
		MatchQuery query = new MatchQuery()
			.withFilter(FilterBuilder.equals(AnswerOption.QUESTION_ID, questionId));
		return this.table.deleteMany(query);
	}

	private Filter IDFilter(java.util.Collection<String> ids) {
		return FilterBuilder.in(BaseModel.ID, ids);
	}
}
