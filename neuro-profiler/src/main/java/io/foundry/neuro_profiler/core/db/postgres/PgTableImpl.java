package io.foundry.neuro_profiler.core.db.postgres;

import io.foundry.neuro_profiler.core.infra.exceptions.InactiveTransactionException;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.core.infra.utils.CollectionUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.transaction.Transactional;

import java.util.Collection;
import java.util.List;

public class PgTableImpl<TABLE, ID> implements PgTable<TABLE, ID> {

    private final EntityManager entityManager;
    private final Class<TABLE> tableClass;

    PgTableImpl(EntityManager entityManager, Class<TABLE> tableClass) {
        this.entityManager = entityManager;
        this.tableClass = tableClass;
    }

    // ============ READ OPERATIONS ============

    @Override
    public TABLE findById(ID id) {
        return entityManager.find(tableClass, id);
    }

    @Override
    public List<TABLE> findByQuery(MatchQuery query) {
        // noinspection unchecked
        return QueryBuilder.createFindQuery(entityManager, tableClass, query).getResultList();
    }

    // ============ WRITE OPERATIONS ============

    @Override
    @Transactional
    public TABLE insertOne(TABLE row) {
        return insertMany(List.of(row)).getFirst();
    }
    @Override
    @Transactional
    public List<TABLE> insertMany(Collection<TABLE> rows) {
        CollectionUtils.consumeValues(rows, entityManager::persist);
        return List.copyOf(rows);
    }

    @Override
    @Transactional
    public boolean updateOne(ID id, Update update) {
        return updateMany(QueryBuilder.createIdQuery(id), update) == 1;
    }

    @Override
    @Transactional
    public long updateMany(MatchQuery query, Update update) {
        if (update == null || update.getOperations().isEmpty()) {
            return 0;
        }
        return QueryBuilder.createUpdateQuery(entityManager, tableClass, query, update).executeUpdate();
    }

    @Override
    @Transactional
    public boolean deleteOne(ID id) {
        return deleteMany(QueryBuilder.createIdQuery(id)) == 1;
    }

    @Override
    @Transactional
    public long deleteMany(MatchQuery query) {
        return QueryBuilder.createDeleteQuery(entityManager, tableClass, query).executeUpdate();
    }

    @Override
    public long count(MatchQuery query) {
        return (long) QueryBuilder.createCountQuery(entityManager, tableClass, query).getSingleResult();
    }

    public EntityTransaction beginTransaction() {
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        return transaction;
    }

    public void commitTransaction(EntityTransaction transaction) {
        if (!transaction.isActive()) {
            throw new InactiveTransactionException(transaction);
        }
        transaction.commit();
    }

    public void rollbackTransaction(EntityTransaction transaction) {
        if (!transaction.isActive()) {
            throw new InactiveTransactionException(transaction);
        }
        transaction.rollback();
    }
}