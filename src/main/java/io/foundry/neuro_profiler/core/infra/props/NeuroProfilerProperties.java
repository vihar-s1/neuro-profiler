package io.foundry.neuro_profiler.core.infra.props;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public interface NeuroProfilerProperties {

    @Nonnull String getOrFail(@Nonnull String key);

    @Nullable String getOrDefault(@Nonnull String key, @Nullable String defaultValue);
}
