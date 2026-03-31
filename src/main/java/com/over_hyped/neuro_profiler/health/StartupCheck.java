package com.over_hyped.neuro_profiler.health;

import com.over_hyped.neuro_profiler.logging.LogLevel;
import com.over_hyped.neuro_profiler.logging.Logger;
import com.over_hyped.neuro_profiler.logging.LoggerFactory;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;

import java.util.concurrent.atomic.AtomicBoolean;

@Startup
@ApplicationScoped
public class StartupCheck implements HealthCheck {

    private static final Logger LOGGER = LoggerFactory.getLogger(StartupCheck.class);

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