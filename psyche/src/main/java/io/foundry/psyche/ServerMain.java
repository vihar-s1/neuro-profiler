/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche;

import io.foundry.psyche.core.infra.lifecycle.OrderedClosable;
import io.foundry.psyche.core.logging.LogLevel;
import io.foundry.psyche.core.logging.Logger;
import io.foundry.psyche.core.logging.LoggerFactory;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;

/**
 * Main entry point for the Neuro-Profiler application.
 */
@QuarkusMain
public class ServerMain implements QuarkusApplication, OrderedClosable {

	private static final Logger LOGGER = LoggerFactory.getLogger(ServerMain.class);

	@Override
	public int run(String... args) {
		try {
			LOGGER.log(LogLevel.INFO, "Starting Neuro-Profiler server");
			initialize();
			LOGGER.log(LogLevel.INFO,"Neuro-Profiler server started successfully");
			Quarkus.waitForExit();
			return 0;
		} catch (Exception ex) {
			LOGGER.log(LogLevel.ERROR, "Failed to start server", ex);
			return 1;
		}
	}

	@Override
	public int priority() {
		// The Lowest priority (should be closed last)
		return Integer.MIN_VALUE;
	}

	@Override
	public void close() {
		LOGGER.log(LogLevel.INFO,"Shutting down Neuro-Profiler server");
		// Any final cleanup can go here
	}

	private void initialize() {
		// Initialization logic here
		// Could load configurations, verify dependencies, etc.
	}
}
