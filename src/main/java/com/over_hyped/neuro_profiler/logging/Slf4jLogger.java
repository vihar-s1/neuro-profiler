package com.over_hyped.neuro_profiler.logging;

import jakarta.enterprise.context.Dependent;
import org.slf4j.event.Level;

import java.util.Arrays;
import java.util.function.Supplier;

public class Slf4jLogger implements Logger {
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

    @SafeVarargs
    @Override
    public final void log(LogLevel level, Supplier<String> message, Supplier<Object>... args) {
        if (isEnabled(level)) {
            Object[] evaluatedArgs = Arrays.stream(args)
                    .map(Supplier::get)
                    .toArray();
            logInternal(level, formatMessage(message.get(), evaluatedArgs), null);
        }
    }

    @SafeVarargs
    @Override
    public final void log(LogLevel level, Supplier<String> message, Throwable th, Supplier<Object>... args) {
        if (isEnabled(level)) {
            Object[] evaluatedArgs = Arrays.stream(args)
                    .map(Supplier::get)
                    .toArray();
            logInternal(level, formatMessage(message.get(), evaluatedArgs), th);
        }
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