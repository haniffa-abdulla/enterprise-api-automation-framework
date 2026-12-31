package com.automation.services;

import static io.restassured.RestAssured.given;

import com.automation.models.AuthRequest;
import com.automation.models.Booking;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/**
 * Client for the Restful Booker API.
 *
 * <p>Methods return the raw {@link Response} so that tests can check both successful and error responses.
 * Operations that need a token accept {@code null}, which sends the request without one.
 */
public final class BookingService {

    private static final String PING = "/ping";
    private static final String AUTH = "/auth";
    private static final String BOOKINGS = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";

    private final RequestSpecification requestSpecification;

    public BookingService(RequestSpecification requestSpecification) {
        this.requestSpecification = requestSpecification;
    }

    /** Calls the health check endpoint. */
    public Response ping() {
        return request().get(PING);
    }

    public Response authenticate(AuthRequest credentials) {
        return request().body(credentials).post(AUTH);
    }

    public Response getBookingIds() {
        return request().get(BOOKINGS);
    }

    public Response getBooking(int id) {
        return request().get(BOOKING_BY_ID, id);
    }

    public Response createBooking(Booking booking) {
        return request().body(booking).post(BOOKINGS);
    }

    public Response updateBooking(int id, Booking booking, String token) {
        return request(token).body(booking).put(BOOKING_BY_ID, id);
    }

    /** Sends only the given fields, which is what distinguishes PATCH from PUT. */
    public Response updateBookingFields(int id, Map<String, Object> fields, String token) {
        return request(token).body(fields).patch(BOOKING_BY_ID, id);
    }

    public Response deleteBooking(int id, String token) {
        return request(token).delete(BOOKING_BY_ID, id);
    }

    private RequestSpecification request() {
        return given().spec(requestSpecification);
    }

    private RequestSpecification request(String token) {
        return token == null ? request() : request().cookie("token", token);
    }
}
