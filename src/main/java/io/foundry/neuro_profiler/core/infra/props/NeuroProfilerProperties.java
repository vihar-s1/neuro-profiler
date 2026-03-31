/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.props;


public interface NeuroProfilerProperties {

	String getString(String key);

	String getString(String key, String defaultValue);

	boolean getBoolean(String key);

	boolean getBoolean(String key, boolean defaultValue);

	int getInt(String key);

	int getInt(String key, int defaultValue);

	long getLong(String key);

	long getLong(String key, long defaultValue);

	float getFloat(String key);

	float getFloat(String key, float defaultValue);

	double getDouble(String key);

	double getDouble(String key, double defaultValue);
}
