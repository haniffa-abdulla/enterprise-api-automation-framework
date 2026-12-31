package com.automation.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Reads JSON files from the classpath into Java objects. */
public final class JsonResource {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonResource() {
    }

    public static <T> T read(String path, Class<T> type) {
        try (InputStream stream = JsonResource.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalArgumentException("JSON resource not found on classpath: " + path);
            }
            return MAPPER.readValue(stream, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read JSON resource: " + path, e);
        }
    }
}
