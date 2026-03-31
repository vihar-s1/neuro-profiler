package io.foundry.neuro_profiler.core.infra.filter;

import io.foundry.neuro_profiler.core.infra.exceptions.MissingValueException;
import io.foundry.neuro_profiler.core.infra.utils.CollectionUtils;
import jakarta.annotation.Nonnull;

public final class FilterUtils {

    private FilterUtils() {}

    public static <T> @Nonnull T getFirstValue(Filter filter) {
        if (filter == null || CollectionUtils.isEmpty(filter.getValues())) {
            throw new MissingValueException("filter.values");
        }
        // noinspection unchecked
        return (T) filter.getValues().getFirst();
    }

    public static <T> @Nonnull Filter getFirstSubFilter(Filter filter) {
        if (filter == null || CollectionUtils.isEmpty(filter.getFilters())) {
            throw new MissingValueException("filter.filters");
        }
        return filter.getFilters().getFirst();
    }
}
