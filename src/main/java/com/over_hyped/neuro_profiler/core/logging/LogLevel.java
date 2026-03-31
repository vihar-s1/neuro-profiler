package com.over_hyped.neuro_profiler.core.logging;

import org.slf4j.event.Level;

import java.util.Map;

public enum LogLevel {
    TRACE(Map.of(Level.class, "TRACE")),
    DEBUG(Map.of(Level.class, "DEBUG")),
    INFO(Map.of(Level.class, "INFO")),
    WARN(Map.of(Level.class, "WARN")),
    ERROR(Map.of(Level.class, "ERROR")),
    ;

    private final Map<Class<?>, String> libraryLevel;

    LogLevel(Map<Class<?>, String> libraryLevel) {
        this.libraryLevel = libraryLevel;
    }

    public String getLibraryLevel(Class<?> libraryClass) {
        return libraryLevel.get(libraryClass);
    }
}
