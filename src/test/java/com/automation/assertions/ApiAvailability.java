package com.automation.assertions;

import com.automation.services.BookingService;

/** Separates "the API is down" from "a test found a problem". */
public final class ApiAvailability {

    private static final int MAX_ATTEMPTS = 3;
    private static final int HEALTHY_STATUS = 201;

    private ApiAvailability() {
    }

    /**
     * Fails the setup of a test class if Restful Booker does not answer its health check. Tests are then reported as
     * skipped and the build still fails, so an outage is never mistaken for a pass. Several attempts are made because
     * the hosted demo can be slow to wake up.
     */
    public static void requireBookerAvailable(BookingService bookingService) {
        String lastProblem = "";
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                int status = bookingService.ping().statusCode();
                if (status == HEALTHY_STATUS) {
                    return;
                }
                lastProblem = "health check returned status " + status;
            } catch (Exception e) {
                lastProblem = e.toString();
            }
        }
        throw new IllegalStateException(
                "API UNAVAILABLE: Restful Booker did not respond correctly after " + MAX_ATTEMPTS
                        + " attempts. This is an infrastructure problem, not a test failure. Last problem: "
                        + lastProblem);
    }
}
