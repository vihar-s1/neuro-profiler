package io.foundry.neuro_profiler.core.infra.props;

import io.foundry.neuro_profiler.core.infra.exceptions.MissingPropertyException;
import io.foundry.neuro_profiler.core.logging.LogLevel;
import io.foundry.neuro_profiler.core.logging.Logger;
import io.foundry.neuro_profiler.core.logging.LoggerFactory;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

@Singleton
public class NeuroProfilerPropertiesImpl implements NeuroProfilerProperties {

    private static final Logger LOGGER = LoggerFactory.getLogger(NeuroProfilerPropertiesImpl.class);
    private final Properties properties;

    @Inject
    public NeuroProfilerPropertiesImpl() {
        this.properties = new Properties();
        loadProperties(Path.of("./neuro_profiler.properties"));
    }

    @Override
    public String getString(String key) {
        return getPropertyValue(key, true);
    }

    @Override
    public String getString(String key, String defaultValue) {
        String value = getPropertyValue(key, false);
        return value == null ? defaultValue : value;
    }

    @Override
    public boolean getBoolean(String key) {
        String value = getPropertyValue(key, true);
        return Boolean.parseBoolean(value);
    }

    @Override
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getPropertyValue(key, false);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }

    @Override
    public int getInt(String key) {
        String value = getPropertyValue(key, true);
        return Integer.parseInt(value);
    }

    @Override
    public int getInt(String key, int defaultValue) {
        String value = getPropertyValue(key, false);
        return value == null ? defaultValue : Integer.parseInt(value);
    }

    @Override
    public long getLong(String key) {
        String value = getPropertyValue(key, true);
        return Long.parseLong(value);
    }

    @Override
    public long getLong(String key, long defaultValue) {
        String value = getPropertyValue(key, false);
        return value == null ? defaultValue : Long.parseLong(value);
    }

    @Override
    public float getFloat(String key) {
        String value = getPropertyValue(key, true);
        return Float.parseFloat(value);
    }

    @Override
    public float getFloat(String key, float defaultValue) {
        String value = getPropertyValue(key, false);
        return value == null ? defaultValue : Float.parseFloat(value);
    }

    @Override
    public double getDouble(String key) {
        String value = getPropertyValue(key, true);
        return Double.parseDouble(value);
    }

    @Override
    public double getDouble(String key, double defaultValue) {
        String value = getPropertyValue(key, false);
        return value == null ? defaultValue : Double.parseDouble(value);
    }

    private String getPropertyValue(String key, boolean failIfMissing) {
        if (!this.properties.contains(key) && failIfMissing) {
            throw new MissingPropertyException(key);
        }
        return properties.getProperty(key);
    }

    private void loadProperties(Path path) {
        try(InputStream is = Files.newInputStream(path)) {
            this.properties.load(is);
        } catch (IOException e) {
            LOGGER.log(LogLevel.WARN, "Failed to load clarify app properties for path: {}", e, path.toAbsolutePath().toString());
        }
    }
}
