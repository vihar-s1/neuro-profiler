package io.foundry.neuro_profiler.core.db.postgres;

import jakarta.inject.Singleton;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Singleton
public final class PgTableFactory {

    private final ConcurrentMap<TableIDPair, PgTable<?, ?>> tableCache;

    public PgTableFactory() {
        this.tableCache = new ConcurrentHashMap<>();
    }

    public <T, ID> PgTable<T, ID> getOrCreate(Class<T> tableClass, Class<ID> idClass) {
        // noinspection unchecked
       return (PgTable<T, ID>) this.tableCache.computeIfAbsent(new TableIDPair(tableClass, idClass), key -> this.tableCache.computeIfAbsent(key, this::create));
    }

    private <T, ID> PgTable<T, ID> create(TableIDPair key) {
        // noinspection unchecked
        return (PgTable<T, ID>) new PgTableImpl<>(key.tableClass);
    }

    private record TableIDPair(Class<?> tableClass, Class<?> idClass) {}
}
