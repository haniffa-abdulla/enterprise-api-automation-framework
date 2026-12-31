package com.automation.assertions;

import static io.restassured.RestAssured.given;

import com.automation.config.ApiConfig;
import com.automation.services.BookingService;
import com.automation.specifications.RequestSpecifications;
import java.util.function.IntSupplier;

/** Separates "the API is down" from "a test found a problem". */
public final class ApiAvailability {

    private static final int MAX_ATTEMPTS = 3;
    private static final int BOOKER_HEALTHY_STATUS = 201;
    private static final int JSON_PLACEHOLDER_HEALTHY_STATUS = 200;

    private ApiAvailability() {
    }

    /**
     * Fails the setup of a test class if Restful Booker does not answer its health check. Tests are then reported as
     * skipped and the build still fails, so an outage is never mistaken for a pass. Several attempts are made because
     * the hosted demo can be slow to wake up.
     */
    public static void requireBookerAvailable(BookingService bookingService) {
        requireAvailable("Restful Booker", BOOKER_HEALTHY_STATUS, () -> bookingService.ping().statusCode());
    }

    /**
     * Same check for JSONPlaceholder. It has no health endpoint, so its base URL is requested instead. HEAD is used
     * because the page itself is not needed. Each attempt is limited by the configured timeouts.
     */
    public static void requireJsonPlaceholderAvailable(ApiConfig config) {
        requireAvailable("JSONPlaceholder", JSON_PLACEHOLDER_HEALTHY_STATUS,
                () -> given().spec(RequestSpecifications.json(config)).head("/").statusCode());
    }

    private static void requireAvailable(String apiName, int healthyStatus, IntSupplier healthCheck) {
        String lastProblem = "";
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                int status = healthCheck.getAsInt();
                if (status == healthyStatus) {
                    return;
                }
                lastProblem = "health check returned status " + status;
            } catch (Exception e) {
                lastProblem = e.toString();
            }
        }
        throw new IllegalStateException(
                "API UNAVAILABLE: " + apiName + " did not respond correctly after " + MAX_ATTEMPTS
                        + " attempts. This is an infrastructure problem, not a test failure. Last problem: "
                        + lastProblem);
    }
}
