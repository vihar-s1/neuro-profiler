package io.foundry.psyche.core.infra.props;

import io.foundry.psyche.core.infra.exceptions.MissingPropertyException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.jboss.logging.Logger;

@Singleton
public class PsychePropertiesImpl implements PsycheProperties {

	private static final Logger LOG = Logger.getLogger(PsychePropertiesImpl.class);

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
		return Boolean.parseBoolean(getPropertyValue(key, true));
	}

	@Override
	public boolean getBoolean(String key, boolean defaultValue) {
		String value = getPropertyValue(key, false);
		return value == null ? defaultValue : Boolean.parseBoolean(value);
	}

	@Override
	public int getInt(String key) {
		return Integer.parseInt(getPropertyValue(key, true));
	}

	@Override
	public int getInt(String key, int defaultValue) {
		String value = getPropertyValue(key, false);
		return value == null ? defaultValue : Integer.parseInt(value);
	}

	@Override
	public long getLong(String key) {
		return Long.parseLong(getPropertyValue(key, true));
	}

	@Override
	public long getLong(String key, long defaultValue) {
		String value = getPropertyValue(key, false);
		return value == null ? defaultValue : Long.parseLong(value);
	}

	@Override
	public float getFloat(String key) {
		return Float.parseFloat(getPropertyValue(key, true));
	}

	@Override
	public float getFloat(String key, float defaultValue) {
		String value = getPropertyValue(key, false);
		return value == null ? defaultValue : Float.parseFloat(value);
	}

	@Override
	public double getDouble(String key) {
		return Double.parseDouble(getPropertyValue(key, true));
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
		try (InputStream is = Files.newInputStream(path)) {
			this.properties.load(is);
		} catch (IOException e) {
			LOG.warnf("Failed to load app properties from %s: %s", path.toAbsolutePath(), e.getMessage());
		}
	}
}
