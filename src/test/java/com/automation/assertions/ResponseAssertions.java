package com.automation.assertions;

import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

/** Checks that are repeated across many tests. Expected values are always supplied by the caller. */
public final class ResponseAssertions {

    private ResponseAssertions() {
    }

    public static void assertJsonResponse(Response response, int expectedStatus) {
        assertThat(response.statusCode()).as("HTTP status code").isEqualTo(expectedStatus);
        response.then().contentType(ContentType.JSON);
    }

    public static void assertEmptyJsonObject(Response response) {
        assertThat(response.jsonPath().getMap("$")).as("response body").isEmpty();
    }
}
