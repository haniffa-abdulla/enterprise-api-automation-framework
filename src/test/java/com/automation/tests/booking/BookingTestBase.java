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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;

/**
 * Login, booking creation and cleanup for tests that need live bookings.
 *
 * <p>The demo environment is shared and is reset regularly, so every test creates the booking it needs, and the
 * booking is deleted after the test whether it passed or failed.
 */
public abstract class BookingTestBase {

    private static final Logger LOG = LoggerFactory.getLogger(BookingTestBase.class);

    private final List<Integer> bookingsToDelete = new ArrayList<>();

    protected BookingService bookingService;
    protected String token;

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

    /** Creates the standard test booking and registers it for cleanup. */
    protected CreatedBooking createBooking() {
        return createBooking(newBooking()).as(CreatedBooking.class);
    }

    /** Creates a booking, registers it for cleanup and returns the raw response. */
    protected Response createBooking(Booking booking) {
        Response response = bookingService.createBooking(booking);
        assertJsonResponse(response, 200);
        Integer id = response.as(CreatedBooking.class).bookingid();
        assertThat(id).as("generated id").isNotNull();
        bookingsToDelete.add(id);
        return response;
    }

    /** Stops cleanup from deleting a booking that the test has already deleted. */
    protected void skipCleanupOf(int id) {
        bookingsToDelete.remove(Integer.valueOf(id));
    }

    protected static Booking newBooking() {
        return JsonResource.read("testdata/new-booking.json", Booking.class);
    }

    protected static Booking replacementBooking() {
        return JsonResource.read("testdata/replacement-booking.json", Booking.class);
    }
}
