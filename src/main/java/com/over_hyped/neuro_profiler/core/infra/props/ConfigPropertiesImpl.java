package com.over_hyped.neuro_profiler.core.infra.props;

import com.over_hyped.neuro_profiler.core.logging.LogLevel;
import com.over_hyped.neuro_profiler.core.logging.Logger;
import com.over_hyped.neuro_profiler.core.logging.LoggerFactory;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

@Singleton
public class ConfigPropertiesImpl implements ConfigProperties {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigPropertiesImpl.class);
    private final Properties properties;

    @Inject
    public ConfigPropertiesImpl() {
        this.properties = new Properties();
        try {
            this.properties.load(ConfigPropertiesImpl.class.getClassLoader().getResourceAsStream("./application.properties"));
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
