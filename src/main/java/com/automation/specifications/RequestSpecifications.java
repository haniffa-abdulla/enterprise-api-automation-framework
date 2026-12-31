package com.automation.specifications;

import com.automation.config.ApiConfig;
import com.automation.utils.ApiLoggingFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Builds the request configuration shared by all services. */
public final class RequestSpecifications {

    private RequestSpecifications() {
    }

    public static RequestSpecification json(ApiConfig config) {
        return new RequestSpecBuilder()
                .setBaseUri(config.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(RestAssuredConfig.config().httpClient(timeouts(config)))
                .addFilter(new ApiLoggingFilter())
                .build();
    }

    private static HttpClientConfig timeouts(ApiConfig config) {
        return HttpClientConfig.httpClientConfig()
                .connectTimeout(config.connectTimeout())
                .readTimeout(config.readTimeout());
    }
}
