package com.over_hyped.neuro_profiler.server;

import com.over_hyped.neuro_profiler.infra.OrderedAutoClosable;
import com.over_hyped.neuro_profiler.logging.LogLevel;
import com.over_hyped.neuro_profiler.logging.Logger;
import com.over_hyped.neuro_profiler.logging.LoggerFactory;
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

    private static final Comparator<OrderedAutoClosable> SHUTDOWN_ORDER =
            Comparator.comparingInt(OrderedAutoClosable::priority)
                    .reversed()
                    .thenComparing(OrderedAutoClosable::getName);

    private final Instance<OrderedAutoClosable> closeables;

    @Inject
    public ShutdownManager(Instance<OrderedAutoClosable> closeables) {
        this.closeables = closeables;
    }

    void onShutdown(@Observes ShutdownEvent event) {
        LOGGER.log(LogLevel.INFO,"Application shutdown initiated - [standard=%s] - closing resources...", event.isStandardShutdown());

        StreamSupport.stream(closeables.spliterator(), false)
                .sorted(SHUTDOWN_ORDER)
                .forEach(this::closeResource);

        LOGGER.log(LogLevel.INFO,"All resources closed - application shutdown complete");
    }

    private void closeResource(OrderedAutoClosable resource) {
        try {
            LOGGER.log(LogLevel.INFO,"Closing resource [priority=%d]: %s",
                    resource.priority(), resource.getName());
            resource.close();
        } catch (Exception e) {
            LOGGER.log(LogLevel.ERROR, "Failed to close resource %s", e, resource.getName());
        }
    }
}