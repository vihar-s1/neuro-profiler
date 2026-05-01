package io.foundry.psyche.core.db.postgres;

import io.foundry.psyche.core.infra.query.MatchQuery;
import io.foundry.psyche.core.infra.update.Update;
import java.util.Collection;
import java.util.List;

public interface PgTable<TABLE, ID> {

	TABLE insertOne(TABLE row);

	List<TABLE> insertMany(Collection<TABLE> rows);

	TABLE mergeOne(TABLE row);

	TABLE findById(ID id);

	List<TABLE> findByQuery(MatchQuery query);

	boolean updateOne(ID id, Update update);

	long updateMany(MatchQuery query, Update update);

	boolean deleteOne(ID id);

	long deleteMany(MatchQuery query);

	long count(MatchQuery query);
}
