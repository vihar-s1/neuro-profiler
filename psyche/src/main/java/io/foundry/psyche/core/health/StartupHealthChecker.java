/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche.core.health;

import io.foundry.psyche.core.logging.LogLevel;
import io.foundry.psyche.core.logging.Logger;
import io.foundry.psyche.core.logging.LoggerFactory;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;

@Liveness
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
