package io.foundry.psyche.core.health;

import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.jboss.logging.Logger;

@Liveness
@Startup
@ApplicationScoped
public class StartupHealthChecker implements HealthCheck {

	private static final Logger LOG = Logger.getLogger(StartupHealthChecker.class);

	private final AtomicBoolean initialized = new AtomicBoolean(false);

	@Override
	public HealthCheckResponse call() {
		return initialized.get()
			? HealthCheckResponse.up("StartupCheck")
			: HealthCheckResponse.down("StartupCheck");
	}

	public void onStartup(@Observes StartupEvent event) {
		if (initialized.compareAndSet(false, true)) {
			LOG.info("Application started successfully");
		}
	}
}
