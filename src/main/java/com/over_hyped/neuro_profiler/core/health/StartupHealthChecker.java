package com.over_hyped.neuro_profiler.core.health;

import com.over_hyped.neuro_profiler.core.logging.LogLevel;
import com.over_hyped.neuro_profiler.core.logging.Logger;
import com.over_hyped.neuro_profiler.core.logging.LoggerFactory;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;

import java.util.concurrent.atomic.AtomicBoolean;

@Startup
@ApplicationScoped
public class StartupHealthChecker implements HealthCheck {

    private static final Logger LOGGER = LoggerFactory.getLogger(StartupHealthChecker.class);

    private final AtomicBoolean initialized = new AtomicBoolean(false);

    @Override
    public HealthCheckResponse call() {
        if (initialized.get()) {
            LOGGER.log(LogLevel.INFO, "Application is initialized and ready.");
            return HealthCheckResponse.up("StartupCheck");
        } else {
            LOGGER.log(LogLevel.WARN, "Application is not yet initialized.");
            return HealthCheckResponse.down("StartupCheck");
        }
    }

    public void onStartup(@Observes StartupEvent startupEvent) {
        if (initialized.compareAndSet(false, true)) {
            // Perform startup initialization logic here
            // This could include loading configurations, initializing resources, etc.
            LOGGER.log(LogLevel.INFO, "Application has started successfully.");
        } else {
            LOGGER.log(LogLevel.ERROR, "Application startup event received but already initialized.");
        }
    }
}