package com.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Immutable API settings, loaded from {@code config/<env>.properties} on the classpath.
 *
 * <p>The environment is chosen with {@code -Denv=<name>}. Any single setting can be overridden with a
 * system property of the same name, for example {@code -Dbase.url=https://example.com}.
 */
public record ApiConfig(String baseUrl, Duration connectTimeout, Duration readTimeout) {

    private static final String DEFAULT_ENVIRONMENT = "qa";

    /** Loads the settings of the default provider, JSONPlaceholder. */
    public static ApiConfig load() {
        return load("base.url");
    }

    /** Loads the settings of the provider whose base URL is stored under the given key. Timeouts are shared. */
    static ApiConfig load(String baseUrlKey) {
        String environment = System.getProperty("env", DEFAULT_ENVIRONMENT);
        Properties properties = readProperties("config/" + environment + ".properties");
        return new ApiConfig(
                required(properties, baseUrlKey),
                requiredMillis(properties, "connect.timeout.ms"),
                requiredMillis(properties, "read.timeout.ms"));
    }

    private static Properties readProperties(String path) {
        try (InputStream stream = ApiConfig.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Configuration file not found on classpath: " + path);
            }
            Properties properties = new Properties();
            properties.load(stream);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read configuration file: " + path, e);
        }
    }

    private static String required(Properties properties, String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration property: " + key);
        }
        return value.trim();
    }

    private static Duration requiredMillis(Properties properties, String key) {
        String value = required(properties, key);
        try {
            return Duration.ofMillis(Long.parseLong(value));
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Property '" + key + "' must be a whole number but was: " + value, e);
        }
    }
}
