package com.over_hyped.neuro_profiler.core.infra.lifecycle;

/**
 * Represents a resource that needs to be closed in a specific order during shutdown.
 * Resources with higher priority values are closed first.
 */
public interface OrderedAutoClosable extends AutoCloseable {

    interface Order {
        int LAST = Integer.MIN_VALUE; // Last to be closed
        int MONGO_RESOURCES = LAST; // Ensure MongoDB resources are closed last so that any DB updates can be carried while shutdown if needed
        int FIRST = Integer.MAX_VALUE; // First to be closed
    }

    /**
     * Returns the order priority for shutdown sequence.
     * Higher values indicate earlier shutdown (closed first).
     *
     * @return the shutdown priority (default is Integer.MAX_VALUE)
     */
    default int priority() {
        return Order.FIRST;
    }

    /**
     * Human-readable name for logging purposes
     */
    default String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    void close() throws Exception;
}