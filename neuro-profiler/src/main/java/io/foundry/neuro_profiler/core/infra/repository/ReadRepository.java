/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.repository;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface ReadRepository<TModel extends BaseModel, ID> {

	TModel findById(ID id);

	Map<String, TModel> findByIds(Collection<ID> ids);

	List<TModel> find(MatchQuery query);
}
