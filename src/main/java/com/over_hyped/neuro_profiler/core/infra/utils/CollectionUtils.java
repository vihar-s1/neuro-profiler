package com.over_hyped.neuro_profiler.core.infra.utils;

import jakarta.annotation.Nonnull;

import java.util.*;
import java.util.function.Function;

/**
 * Generic Operations related to Collection and Map interface
 */
public final class CollectionUtils {

    private CollectionUtils() {}

    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    public static boolean isNotEmpty(Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    public static boolean isNotEmpty(Map<?, ?> map) {
        return map != null && !map.isEmpty();
    }

    public static <T, V> @Nonnull List<T> transformToList(Collection<V> values, Function<V, T> transformer) {
        if (isEmpty(values)) {
            return Collections.emptyList();
        }
        return values.stream().map(transformer).toList();
    }


}
