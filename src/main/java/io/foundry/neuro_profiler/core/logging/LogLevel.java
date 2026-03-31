/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.logging;

import java.util.Map;
import org.slf4j.event.Level;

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
