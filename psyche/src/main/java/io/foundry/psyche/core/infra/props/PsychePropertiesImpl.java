/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche.core.infra.props;

import io.foundry.psyche.core.infra.exceptions.MissingPropertyException;
import io.foundry.psyche.core.logging.LogLevel;
import io.foundry.psyche.core.logging.Logger;
import io.foundry.psyche.core.logging.LoggerFactory;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@Singleton
public class PsychePropertiesImpl implements PsycheProperties {

	private static final Logger LOGGER = LoggerFactory.getLogger(PsychePropertiesImpl.class);
	private final Properties properties;

	@Inject
	public PsychePropertiesImpl() {
		this.properties = new Properties();
		loadProperties(Path.of("./psyche.properties"));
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
		if (!this.properties.containsKey(key) && failIfMissing) {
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
