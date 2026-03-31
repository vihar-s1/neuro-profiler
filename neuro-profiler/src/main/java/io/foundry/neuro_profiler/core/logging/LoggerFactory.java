/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.logging;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LoggerFactory {

	public static Logger getLogger(Class<?> clazz) {
		return new Slf4jLogger(clazz);
	}
}
