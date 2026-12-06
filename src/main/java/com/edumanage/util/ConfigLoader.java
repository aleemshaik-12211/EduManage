package com.edumanage.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads database configuration from classpath {@code db.properties} with environment overrides.
 */
public final class ConfigLoader {
    private static final String PROPERTIES_FILE = "/db.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigLoader() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = ConfigLoader.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load " + PROPERTIES_FILE, ex);
        }
        return props;
    }

    public static String get(String key, String envVar, String defaultValue) {
        String envVal = envVar != null ? System.getenv(envVar) : null;
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = PROPERTIES.getProperty(key);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        String val = PROPERTIES.getProperty(key);
        if (val == null || val.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }
}
