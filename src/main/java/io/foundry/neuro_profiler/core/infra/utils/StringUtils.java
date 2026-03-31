/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.utils;

import jakarta.annotation.Nonnull;

public final class StringUtils {

	private StringUtils() {}

	public static boolean isEmpty(String str) {
		return str == null || str.isEmpty();
	}

	public static boolean isNotEmpty(String str) {
		return str != null && !str.isEmpty();
	}

	public static boolean isBlank(String str) {
		return str == null || str.isBlank();
	}

	public static boolean isNotBlank(String str) {
		return str != null && !str.isBlank();
	}

    public static @Nonnull String toSnakeCase(String str) {
        if (isBlank(str)) {
            return "";
        }
        // Convert camelCase to snake_case using regex
        String snakeCase = str.replaceAll("([a-z])([A-Z])", "$1_$2")
                .replaceAll("([A-Z])([A-Z][a-z])", "$1_$2")
                .replaceAll("_{2,}", "_")
                .toLowerCase();

        // Remove leading/trailing underscores
        snakeCase = snakeCase.replaceAll("^_+|_+$", "");

        return snakeCase;
    }
}
