package com.over_hyped.neuro_profiler;

import com.over_hyped.neuro_profiler.core.infra.lifecycle.OrderedAutoClosable;
import com.over_hyped.neuro_profiler.core.logging.LogLevel;
import com.over_hyped.neuro_profiler.core.logging.Logger;
import com.over_hyped.neuro_profiler.core.logging.LoggerFactory;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;

/**
 * Main entry point for the Neuro-Profiler application.
 */
@QuarkusMain
public class ServerMain implements QuarkusApplication, OrderedAutoClosable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServerMain.class);

    @Override
    public int run(String... args) {
        try {
            LOGGER.log(LogLevel.INFO, "Starting Neuro-Profiler server");
            initialize();
            LOGGER.log(LogLevel.INFO,"Neuro-Profiler server started successfully");
            Quarkus.waitForExit();
            return 0;
        } catch (Exception e) {
            LOGGER.log(LogLevel.ERROR, "Failed to start server", e);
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