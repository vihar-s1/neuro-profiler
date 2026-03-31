package com.over_hyped.neuro_profiler.core.infra.props;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public interface ConfigProperties {

    @Nonnull String getOrFail(@Nonnull String key);

    @Nullable String getOrDefault(@Nonnull String key, @Nullable String defaultValue);
}
