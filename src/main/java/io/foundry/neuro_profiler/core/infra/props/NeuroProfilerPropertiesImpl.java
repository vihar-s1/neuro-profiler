package io.foundry.neuro_profiler.core.infra.props;

import io.foundry.neuro_profiler.core.logging.LogLevel;
import io.foundry.neuro_profiler.core.logging.Logger;
import io.foundry.neuro_profiler.core.logging.LoggerFactory;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

@Singleton
public class NeuroProfilerPropertiesImpl implements NeuroProfilerProperties {

    private static final Logger LOGGER = LoggerFactory.getLogger(NeuroProfilerPropertiesImpl.class);
    private final Properties properties;

    @Inject
    public NeuroProfilerPropertiesImpl() {
        this.properties = new Properties();
        try {
            this.properties.load(NeuroProfilerPropertiesImpl.class.getClassLoader().getResourceAsStream("./application.properties"));
        } catch (IOException | NullPointerException e) {
            LOGGER.log(LogLevel.WARN, "Failed to load properties from properties file", e);
        }
    }

    @Nonnull
    @Override
    public String getOrFail(@Nonnull String key) {
        return Objects.requireNonNull(this.properties.getProperty(key), () -> "Error fetching property " + key);
    }

    @Nullable
    @Override
    public String getOrDefault(@Nonnull String key, @Nullable String defaultValue) {
        return this.properties.getProperty(key, defaultValue);
    }
}
