/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.logging;

import java.util.function.Supplier;

public interface Logger {

	void log(LogLevel level, String message);

	void log(LogLevel level, String message, Throwable th);

	void log(LogLevel level, Supplier<String> message);

	void log(LogLevel level, Supplier<String> message, Throwable th);

	void log(LogLevel level, String message, Object... args);

	void log(LogLevel level, String message, Throwable th, Object... args);

	void log(LogLevel level, Supplier<String> message, Supplier<Object>... args);

	void log(LogLevel level, Supplier<String> message, Throwable th, Supplier<Object>... args);
}
