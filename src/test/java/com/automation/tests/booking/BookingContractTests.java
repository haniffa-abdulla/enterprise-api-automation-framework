package com.automation.tests.booking;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import com.automation.models.Booking;
import com.automation.models.CreatedBooking;
import io.restassured.response.Response;
import java.util.Map;
import org.testng.annotations.Test;

/** Structure of live {@code /booking} responses. */
public class BookingContractTests extends BookingTestBase {

    static final String BOOKING_SCHEMA = "schemas/booking-schema.json";
    static final String CREATED_BOOKING_SCHEMA = "schemas/created-booking-schema.json";
    static final String BOOKING_LIST_SCHEMA = "schemas/booking-list-schema.json";

    @Test(description = "GET /booking matches the booking list schema")
    public void bookingListMatchesSchema() {
        // Guarantees that the shared list is not empty.
        createBooking();

        Response response = bookingService.getBookingIds();

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(BOOKING_LIST_SCHEMA));
    }

    @Test(description = "GET /booking/{id} matches the booking schema")
    public void singleBookingMatchesSchema() {
        int id = createBooking().bookingid();

        Response response = bookingService.getBooking(id);

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(BOOKING_SCHEMA));
    }

    @Test(description = "GET /booking/{id} matches the booking schema when the optional field was not submitted")
    public void bookingWithoutAdditionalNeedsMatchesSchema() {
        Booking complete = newBooking();
        Booking withoutAdditionalNeeds = new Booking(complete.firstname(), complete.lastname(),
                complete.totalprice(), complete.depositpaid(), complete.bookingdates(), null);
        int id = createBooking(withoutAdditionalNeeds).as(CreatedBooking.class).bookingid();

        Response response = bookingService.getBooking(id);

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(BOOKING_SCHEMA));
    }

    @Test(description = "POST /booking matches the created booking schema, including the nested booking")
    public void createdBookingMatchesSchema() {
        Response response = createBooking(newBooking());

        response.then().body(matchesJsonSchemaInClasspath(CREATED_BOOKING_SCHEMA));
    }

    @Test(description = "PUT /booking/{id} returns a body that matches the booking schema")
    public void replacedBookingMatchesSchema() {
        int id = createBooking().bookingid();

        Response response = bookingService.updateBooking(id, replacementBooking(), token);

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(BOOKING_SCHEMA));
    }

    @Test(description = "PATCH /booking/{id} returns a complete body that matches the booking schema")
    public void updatedBookingMatchesSchema() {
        int id = createBooking().bookingid();

        Response response = bookingService.updateBookingFields(id, Map.of("firstname", "Meera"), token);

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(BOOKING_SCHEMA));
    }
}
