package io.foundry.neuro_profiler.core.db.postgres;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import jakarta.persistence.EntityTransaction;

import java.util.Collection;
import java.util.List;

public interface PgTable<TABLE, ID> {

    TABLE insertOne(TABLE row);

    List<TABLE> insertMany(Collection<TABLE> rows);

    TABLE findById(ID id);

    List<TABLE> findByQuery(MatchQuery query);

    boolean updateOne(ID id, Update update);

    long updateMany(MatchQuery query, Update update);

    boolean deleteOne(ID id);

    long deleteMany(MatchQuery query);

    long count(MatchQuery query);

    EntityTransaction beginTransaction();

    void commitTransaction(EntityTransaction transaction);

    void rollbackTransaction(EntityTransaction transaction);
}
