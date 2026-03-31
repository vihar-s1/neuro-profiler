package com.over_hyped.neuro_profiler.server;

import com.over_hyped.neuro_profiler.infra.OrderedAutoClosable;
import io.quarkus.runtime.ShutdownEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.Comparator;
import java.util.stream.StreamSupport;

/**
 * Manages the orderly shutdown of application resources.
 */
@ApplicationScoped
public class ShutdownManager {
    private static final Logger LOG = Logger.getLogger(ShutdownManager.class);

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
        LOG.infof("Application shutdown initiated - [standard=%s] - closing resources...", event.isStandardShutdown());

        StreamSupport.stream(closeables.spliterator(), false)
                .sorted(SHUTDOWN_ORDER)
                .forEach(this::closeResource);

        LOG.info("All resources closed - application shutdown complete");
    }

    private void closeResource(OrderedAutoClosable resource) {
        try {
            LOG.infof("Closing resource [priority=%d]: %s",
                    resource.priority(), resource.getName());
            resource.close();
        } catch (Exception e) {
            LOG.errorf(e, "Failed to close resource %s", resource.getName());
        }
    }
}