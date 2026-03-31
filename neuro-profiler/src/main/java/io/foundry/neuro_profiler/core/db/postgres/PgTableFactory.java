package io.foundry.neuro_profiler.core.db.postgres;

import jakarta.inject.Singleton;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Singleton
public final class PgTableFactory {

    private final EntityManager entityManager;
    private final ConcurrentMap<TableIDPair, PgTable<?, ?>> tableCache;

    @Inject
    public PgTableFactory(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.tableCache = new ConcurrentHashMap<>();
    }

    public <T, ID> PgTable<T, ID> getOrCreate(Class<T> tableClass, Class<ID> idClass) {
        // noinspection unchecked
        return (PgTable<T, ID>) this.tableCache.computeIfAbsent(
                new TableIDPair(tableClass, idClass),
                key -> create(tableClass)
        );
    }

    private <T, ID> PgTable<T, ID> create(Class<T> tableClass) {
        if (entityManager == null) {
            throw new IllegalStateException("EntityManager is null. Check JPA configuration.");
        }
        return new PgTableImpl<>(entityManager, tableClass);
    }

    private record TableIDPair(Class<?> tableClass, Class<?> idClass) {}
}
