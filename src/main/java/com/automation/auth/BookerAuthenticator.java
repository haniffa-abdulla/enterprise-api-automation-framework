package com.automation.auth;

import com.automation.models.AuthRequest;
import com.automation.models.AuthResponse;
import com.automation.services.BookingService;
import io.restassured.response.Response;

/** Obtains Restful Booker tokens for operations that need one. */
public final class BookerAuthenticator {

    private final BookingService bookingService;
    private final AuthRequest credentials;

    public BookerAuthenticator(BookingService bookingService, AuthRequest credentials) {
        this.bookingService = bookingService;
        this.credentials = credentials;
    }

    /**
     * Logs in and returns a new token.
     *
     * @throws IllegalStateException if no token is returned. The API answers a rejected login with status 200, so
     *     the token itself has to be checked.
     */
    public String obtainToken() {
        Response response = bookingService.authenticate(credentials);
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Restful Booker login failed with status " + response.statusCode());
        }
        AuthResponse result = response.as(AuthResponse.class);
        if (result.token() == null || result.token().isBlank()) {
            throw new IllegalStateException("Restful Booker rejected the login: " + result.reason());
        }
        return result.token();
    }
}
