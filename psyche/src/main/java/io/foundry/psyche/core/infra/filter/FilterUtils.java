package io.foundry.psyche.core.infra.filter;

import io.foundry.psyche.core.infra.exceptions.MissingValueException;
import io.foundry.psyche.core.infra.utils.CollectionUtils;
import jakarta.annotation.Nonnull;

public final class FilterUtils {

	private FilterUtils() {}

	@Nonnull
	public static <T> T getFirstValue(Filter filter) {
		if (filter == null || CollectionUtils.isEmpty(filter.getValues())) {
			throw new MissingValueException("filter.values");
		}
		// noinspection unchecked
		return (T) filter.getValues().getFirst();
	}

	@Nonnull
	public static Filter getFirstSubFilter(Filter filter) {
		if (filter == null || CollectionUtils.isEmpty(filter.getFilters())) {
			throw new MissingValueException("filter.filters");
		}
		return filter.getFilters().getFirst();
	}
}
