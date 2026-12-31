package com.automation.tests.authentication;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.assertions.ApiAvailability;
import com.automation.config.BookerConfig;
import com.automation.models.AuthRequest;
import com.automation.models.AuthResponse;
import com.automation.services.BookingService;
import com.automation.specifications.BookerRequestSpecifications;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Behaviour of the Restful Booker {@code /auth} endpoint.
 *
 * <p>The API answers a rejected login with status 200, so these tests check the body to tell success from failure.
 */
public class AuthenticationApiTests {

    private BookingService bookingService;

    @BeforeClass
    public void createService() {
        bookingService = new BookingService(BookerRequestSpecifications.json(BookerConfig.api()));
        ApiAvailability.requireBookerAvailable(bookingService);
    }

    @Test(description = "POST /auth returns a token for valid credentials")
    public void validCredentialsReturnToken() {
        Response response = bookingService.authenticate(BookerConfig.credentials());

        assertJsonResponse(response, 200);
        AuthResponse result = response.as(AuthResponse.class);
        assertThat(result.reason()).as("rejection reason").isNull();
        // Compared as a boolean so that a failure message can never contain the token.
        assertThat(result.token() != null && !result.token().isBlank()).as("token is present").isTrue();
    }

    @Test(description = "POST /auth rejects a valid username with a wrong password")
    public void wrongPasswordIsRejected() {
        AuthRequest wrongPassword = new AuthRequest(BookerConfig.credentials().username(), "wrong-password");

        assertRejected(bookingService.authenticate(wrongPassword));
    }

    @Test(description = "POST /auth rejects an unknown username")
    public void unknownUserIsRejected() {
        assertRejected(bookingService.authenticate(new AuthRequest("unknown-user", "wrong-password")));
    }

    @DataProvider
    public Object[][] incompleteCredentials() {
        return new Object[][] {
            {new AuthRequest(null, null)},
            {new AuthRequest("unknown-user", null)},
            {new AuthRequest(null, "wrong-password")}
        };
    }

    @Test(dataProvider = "incompleteCredentials", description = "POST /auth rejects missing credentials")
    public void missingCredentialsAreRejected(AuthRequest incompleteCredentials) {
        assertRejected(bookingService.authenticate(incompleteCredentials));
    }

    private static void assertRejected(Response response) {
        assertJsonResponse(response, 200);
        assertThat(response.as(AuthResponse.class)).isEqualTo(new AuthResponse(null, "Bad credentials"));
    }
}
