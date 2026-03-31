/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.repository;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;

public interface Repository<TModel extends BaseModel, ID> extends ReadRepository<TModel, ID> {

	boolean insert(TModel document);

	TModel findAndReplace(ID id, TModel document);

	TModel findAndReplace(ID id, TModel document, boolean returnUpdated);

	boolean updateOne(ID id, Update update);

	long updateMany(MatchQuery query, Update update);

	boolean deleteOne(ID id);

	long deleteMany(MatchQuery query);

	long count(MatchQuery query);
}
