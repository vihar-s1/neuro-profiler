package com.over_hyped.neuro_profiler.infra;

/**
 * Represents a resource that needs to be closed in a specific order during shutdown.
 * Resources with higher priority values are closed first.
 */
public interface OrderedAutoClosable extends AutoCloseable {

    /**
     * Returns the order priority for shutdown sequence.
     * Higher values indicate earlier shutdown (closed first).
     *
     * @return the shutdown priority (default is Integer.MAX_VALUE)
     */
    default int priority() {
        return Integer.MAX_VALUE;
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