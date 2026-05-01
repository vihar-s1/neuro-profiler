package io.foundry.psyche.core.infra.update;

import io.foundry.psyche.core.infra.exceptions.MissingValueException;
import io.foundry.psyche.core.infra.utils.CollectionUtils;

public final class UpdateUtils {

	private UpdateUtils() {}

	public static <T> T getFirstValue(Operation operation) {
		if (operation == null || CollectionUtils.isEmpty(operation.getValues())) {
			throw new MissingValueException("operation.values");
		}
		// noinspection unchecked
		return (T) operation.getValues().getFirst();
	}
}
