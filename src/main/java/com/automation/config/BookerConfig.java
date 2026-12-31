package com.automation.config;

import com.automation.models.AuthRequest;

/** Settings for the Restful Booker API. */
public final class BookerConfig {

    private static final String BASE_URL_KEY = "booker.base.url";
    private static final String USERNAME_VARIABLE = "BOOKER_USERNAME";
    private static final String PASSWORD_VARIABLE = "BOOKER_PASSWORD";

    private BookerConfig() {
    }

    public static ApiConfig api() {
        return ApiConfig.load(BASE_URL_KEY);
    }

    /**
     * Reads the credentials from environment variables only. System properties are deliberately not supported,
     * because Surefire writes them to its XML reports.
     */
    public static AuthRequest credentials() {
        return new AuthRequest(requiredVariable(USERNAME_VARIABLE), requiredVariable(PASSWORD_VARIABLE));
    }

    private static String requiredVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Restful Booker tests need the environment variable " + name);
        }
        return value;
    }
}
