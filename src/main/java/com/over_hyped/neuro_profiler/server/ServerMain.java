package com.over_hyped.neuro_profiler.server;

import com.over_hyped.neuro_profiler.infra.OrderedAutoClosable;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import org.jboss.logging.Logger;

/**
 * Main entry point for the Neuro-Profiler application.
 */
@QuarkusMain
public class ServerMain implements QuarkusApplication, OrderedAutoClosable {

    private static final Logger LOGGER = Logger.getLogger(ServerMain.class);

    @Override
    public int run(String... args) {
        try {
            LOGGER.info("Starting Neuro-Profiler server");
            initialize();
            LOGGER.info("Neuro-Profiler server started successfully");
            Quarkus.waitForExit();
            return 0;
        } catch (Exception e) {
            LOGGER.error("Failed to start server", e);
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
        LOGGER.info("Shutting down Neuro-Profiler server");
        // Any final cleanup can go here
    }

    private void initialize() {
        // Initialization logic here
        // Could load configurations, verify dependencies, etc.
    }
}