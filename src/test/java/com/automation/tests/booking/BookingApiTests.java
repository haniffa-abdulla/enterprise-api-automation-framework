package com.automation.tests.booking;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.assertions.ApiAvailability;
import com.automation.auth.BookerAuthenticator;
import com.automation.config.BookerConfig;
import com.automation.models.Booking;
import com.automation.models.CreatedBooking;
import com.automation.services.BookingService;
import com.automation.specifications.BookerRequestSpecifications;
import com.automation.utils.JsonResource;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Behaviour of the Restful Booker {@code /booking} endpoints.
 *
 * <p>The demo environment is shared and is reset regularly, so every test creates the booking it needs, and the
 * booking is deleted after the test whether it passed or failed.
 */
public class BookingApiTests {

    private static final Logger LOG = LoggerFactory.getLogger(BookingApiTests.class);

    private final List<Integer> bookingsToDelete = new ArrayList<>();

    private BookingService bookingService;
    private String token;

    @BeforeClass
    public void createServiceAndLogIn() {
        bookingService = new BookingService(BookerRequestSpecifications.json(BookerConfig.api()));
        ApiAvailability.requireBookerAvailable(bookingService);
        token = new BookerAuthenticator(bookingService, BookerConfig.credentials()).obtainToken();
    }

    /** Only warns on failure, because a leftover demo booking must not turn into a failure of the next test. */
    @AfterMethod(alwaysRun = true)
    public void deleteCreatedBookings() {
        for (int id : bookingsToDelete) {
            try {
                int status = bookingService.deleteBooking(id, token).statusCode();
                if (status != 201) {
                    LOG.warn("Cleanup of booking {} returned status {}", id, status);
                }
            } catch (Exception e) {
                LOG.warn("Cleanup of booking {} failed", id, e);
            }
        }
        bookingsToDelete.clear();
    }

    @Test(description = "GET /booking lists the id of an existing booking")
    public void getBookingIdsIncludesExistingBooking() {
        int id = createBooking().bookingid();

        Response response = bookingService.getBookingIds();

        assertJsonResponse(response, 200);
        assertThat(response.jsonPath().getList("bookingid", Integer.class)).contains(id);
    }

    @Test(description = "GET /booking/{id} returns the details of a booking")
    public void getBookingByIdReturnsBookingDetails() {
        int id = createBooking().bookingid();

        Response response = bookingService.getBooking(id);

        assertJsonResponse(response, 200);
        assertThat(response.as(Booking.class)).isEqualTo(newBooking());
    }

    @Test(description = "POST /booking returns a generated id and the submitted details")
    public void createBookingReturnsIdAndSubmittedDetails() {
        CreatedBooking created = createBooking();

        assertThat(created.bookingid()).as("generated id").isPositive();
        assertThat(created.booking()).isEqualTo(newBooking());
    }

    @Test(description = "PUT /booking/{id} replaces every field")
    public void updateBookingReplacesAllFields() {
        int id = createBooking().bookingid();
        Booking replacement = replacementBooking();

        Response response = bookingService.updateBooking(id, replacement, token);

        assertJsonResponse(response, 200);
        assertThat(response.as(Booking.class)).isEqualTo(replacement);
        assertStoredBooking(id, replacement);
    }

    @Test(description = "PATCH /booking/{id} changes only the submitted fields")
    public void updateBookingFieldsChangesOnlySubmittedFields() {
        int id = createBooking().bookingid();
        Booking original = newBooking();
        Booking expected = new Booking("Meera", original.lastname(), 99, original.depositpaid(),
                original.bookingdates(), original.additionalneeds());

        Response response = bookingService.updateBookingFields(
                id, Map.of("firstname", expected.firstname(), "totalprice", expected.totalprice()), token);

        assertJsonResponse(response, 200);
        assertThat(response.as(Booking.class)).isEqualTo(expected);
        assertStoredBooking(id, expected);
    }

    @Test(description = "DELETE /booking/{id} answers a successful delete with status 201")
    public void deleteBookingSucceeds() {
        int id = createBooking().bookingid();

        Response response = bookingService.deleteBooking(id, token);

        assertStatus(response, 201);
        bookingsToDelete.remove(Integer.valueOf(id));
    }

    @Test(description = "GET /booking/{id} returns 404 after the booking is deleted")
    public void getDeletedBookingReturnsNotFound() {
        int id = createBooking().bookingid();
        assertStatus(bookingService.deleteBooking(id, token), 201);
        bookingsToDelete.remove(Integer.valueOf(id));

        assertStatus(bookingService.getBooking(id), 404);
    }

    @DataProvider
    public Object[][] unknownBookingIds() {
        return new Object[][] {{-1}, {0}, {Integer.MAX_VALUE}};
    }

    @Test(dataProvider = "unknownBookingIds", description = "GET /booking/{id} returns 404 for an unknown id")
    public void getBookingWithUnknownIdReturnsNotFound(int unknownId) {
        assertStatus(bookingService.getBooking(unknownId), 404);
    }

    @DataProvider
    public Object[][] unusableTokens() {
        return new Object[][] {{"missing token", null}, {"invalid token", "not-a-real-token"}};
    }

    @Test(dataProvider = "unusableTokens", description = "PUT /booking/{id} is forbidden without a valid token")
    public void updateBookingWithoutValidTokenIsForbidden(String scenario, String unusableToken) {
        int id = createBooking().bookingid();

        assertStatus(bookingService.updateBooking(id, replacementBooking(), unusableToken), 403);
        assertStoredBooking(id, newBooking());
    }

    @Test(dataProvider = "unusableTokens", description = "PATCH /booking/{id} is forbidden without a valid token")
    public void updateBookingFieldsWithoutValidTokenIsForbidden(String scenario, String unusableToken) {
        int id = createBooking().bookingid();

        assertStatus(bookingService.updateBookingFields(id, Map.of("firstname", "Meera"), unusableToken), 403);
        assertStoredBooking(id, newBooking());
    }

    @Test(dataProvider = "unusableTokens", description = "DELETE /booking/{id} is forbidden without a valid token")
    public void deleteBookingWithoutValidTokenIsForbidden(String scenario, String unusableToken) {
        int id = createBooking().bookingid();

        assertStatus(bookingService.deleteBooking(id, unusableToken), 403);
        assertStoredBooking(id, newBooking());
    }

    /** Creates a booking and registers it for cleanup. */
    private CreatedBooking createBooking() {
        Response response = bookingService.createBooking(newBooking());
        assertJsonResponse(response, 200);
        CreatedBooking created = response.as(CreatedBooking.class);
        bookingsToDelete.add(created.bookingid());
        return created;
    }

    private void assertStoredBooking(int id, Booking expected) {
        Response response = bookingService.getBooking(id);
        assertJsonResponse(response, 200);
        assertThat(response.as(Booking.class)).as("stored booking").isEqualTo(expected);
    }

    /** For responses with a plain text body, which is how the API answers deletes and errors. */
    private static void assertStatus(Response response, int expectedStatus) {
        assertThat(response.statusCode()).as("HTTP status code").isEqualTo(expectedStatus);
    }

    private static Booking newBooking() {
        return JsonResource.read("testdata/new-booking.json", Booking.class);
    }

    private static Booking replacementBooking() {
        return JsonResource.read("testdata/replacement-booking.json", Booking.class);
    }
}
