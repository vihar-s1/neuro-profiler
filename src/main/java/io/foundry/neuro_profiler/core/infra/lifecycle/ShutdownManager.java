package io.foundry.neuro_profiler.core.infra.lifecycle;

import io.foundry.neuro_profiler.core.logging.LogLevel;
import io.foundry.neuro_profiler.core.logging.Logger;
import io.foundry.neuro_profiler.core.logging.LoggerFactory;
import io.quarkus.runtime.ShutdownEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.Comparator;
import java.util.stream.StreamSupport;

/**
 * Manages the orderly shutdown of application resources.
 */
@ApplicationScoped
public class ShutdownManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ShutdownManager.class);

    private static final Comparator<OrderedClosable> SHUTDOWN_ORDER =
            Comparator.comparingInt(OrderedClosable::priority)
                    .reversed()
                    .thenComparing(OrderedClosable::getName);

    private final Instance<OrderedClosable> closeables;

    @Inject
    public ShutdownManager(Instance<OrderedClosable> closeables) {
        this.closeables = closeables;
    }

    void onShutdown(@Observes ShutdownEvent event) {
        LOGGER.log(LogLevel.INFO,"Application shutdown initiated - [standard=%s] - closing resources...", event.isStandardShutdown());

        StreamSupport.stream(closeables.spliterator(), false)
                .sorted(SHUTDOWN_ORDER)
                .forEach(this::closeResource);

        LOGGER.log(LogLevel.INFO,"All resources closed - application shutdown complete");
    }

    private void closeResource(OrderedClosable resource) {
        try {
            LOGGER.log(LogLevel.INFO,"Closing resource [priority=%d]: %s",
                    resource.priority(), resource.getName());
            resource.close();
        } catch (Exception ex) {
            LOGGER.log(LogLevel.ERROR, "Failed to close resource %s", ex, resource.getName());
        }
    }
}