/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.utils;

import jakarta.annotation.Nonnull;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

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

	public static <K, V> @Nonnull Map<K, V> transformToMap(Collection<V> values, Function<V, K> keyGenerator) {
		if (isEmpty(values)) {
			return Collections.emptyMap();
		}
		return values.stream().collect(Collectors.toMap(keyGenerator,Function.identity()));
	}


	public static <V> void consumeValues(Collection<V> values, Consumer<V> consumer) {
		if (CollectionUtils.isEmpty(values) || consumer == null) {
			return;
		}
		values.forEach(consumer);
	}
}
