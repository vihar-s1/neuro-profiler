/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.logging;

import java.util.Arrays;
import java.util.function.Supplier;
import org.slf4j.event.Level;

public final class Slf4jLogger implements Logger {

	private final org.slf4j.Logger delegate;

	public Slf4jLogger(Class<?> clazz) {
		this.delegate = org.slf4j.LoggerFactory.getLogger(clazz);
	}

	@Override
	public void log(LogLevel level, String message) {
		logInternal(level, message, null);
	}

	@Override
	public void log(LogLevel level, String message, Throwable th) {
		logInternal(level, message, th);
	}

	@Override
	public void log(LogLevel level, Supplier<String> message) {
		if (isEnabled(level)) {
			logInternal(level, message.get(), null);
		}
	}

	@Override
	public void log(LogLevel level, Supplier<String> message, Throwable th) {
		if (isEnabled(level)) {
			logInternal(level, message.get(), th);
		}
	}

	@Override
	public void log(LogLevel level, String message, Object... args) {
		if (isEnabled(level)) {
			logInternal(level, formatMessage(message, args), null);
		}
	}

	@Override
	public void log(LogLevel level, String message, Throwable th, Object... args) {
		if (isEnabled(level)) {
			logInternal(level, formatMessage(message, args), th);
		}
	}

	@Override
	public void log(LogLevel level, Supplier<String> message, Supplier<?>... args) {
		if (isEnabled(level)) {
			Object[] evaluatedArgs = evaluatedSuppliers(args);
			logInternal(level, formatMessage(message.get(), evaluatedArgs), null);
		}
	}

	@Override
	public void log(LogLevel level, Supplier<String> message, Throwable th, Supplier<?>... args) {
		if (isEnabled(level)) {
			Object[] evaluatedArgs = evaluatedSuppliers(args);
			logInternal(level, formatMessage(message.get(), evaluatedArgs), th);
		}
	}

	private static Object[] evaluatedSuppliers(Supplier<?>[] args) {
		if (args == null || args.length == 0) {
			return new Object[0];
		}
		return Arrays.stream(args).map(Supplier::get).toArray();
	}

	private void logInternal(LogLevel level, String message, Throwable th) {
		delegate.makeLoggingEventBuilder(getSlf4jLevel(level)).setCause(th).log(message);
	}

	private boolean isEnabled(LogLevel level) {
		return delegate.isEnabledForLevel(getSlf4jLevel(level));
	}

	private static String formatMessage(String message, Object... args) {
		if (args == null || args.length == 0) {
			return message;
		}
		return String.format(message, args);
	}

	private static Level getSlf4jLevel(LogLevel logLevel) {
		return Level.valueOf(logLevel.getLibraryLevel(Level.class));
	}
}
