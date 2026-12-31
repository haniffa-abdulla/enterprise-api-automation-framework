package com.automation.specifications;

import com.automation.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

/** Adapts the shared request configuration to Restful Booker. */
public final class BookerRequestSpecifications {

    private BookerRequestSpecifications() {
    }

    /**
     * Sends exactly {@code application/json} as the Accept header. {@code ContentType.JSON} expands to a list of
     * types, which Restful Booker does not recognise.
     */
    public static RequestSpecification json(ApiConfig config) {
        return new RequestSpecBuilder()
                .addRequestSpecification(RequestSpecifications.json(config))
                .setAccept("application/json")
                .build();
    }
}
