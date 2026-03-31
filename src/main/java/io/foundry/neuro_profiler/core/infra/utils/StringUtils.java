/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.utils;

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
}
