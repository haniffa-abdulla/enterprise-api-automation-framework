package com.automation.tests;

import static com.automation.assertions.ResponseAssertions.assertEmptyJsonObject;
import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.assertions.ApiAvailability;
import com.automation.config.ApiConfig;
import com.automation.models.User;
import com.automation.models.User.Address;
import com.automation.models.User.Company;
import com.automation.models.User.Geo;
import com.automation.services.UsersService;
import com.automation.specifications.RequestSpecifications;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Functional behaviour of the {@code /users} resource. */
public class UsersApiTests {

    private static final int TOTAL_USERS = 10;

    private static final User KNOWN_USER = new User(
            1,
            "Leanne Graham",
            "Bret",
            "Sincere@april.biz",
            new Address("Kulas Light", "Apt. 556", "Gwenborough", "92998-3874", new Geo("-37.3159", "81.1496")),
            "1-770-736-8031 x56442",
            "hildegard.org",
            new Company("Romaguera-Crona", "Multi-layered client-server neural-net", "harness real-time e-markets"));

    private UsersService usersService;

    @BeforeClass
    public void createService() {
        ApiConfig config = ApiConfig.load();
        ApiAvailability.requireJsonPlaceholderAvailable(config);
        usersService = new UsersService(RequestSpecifications.json(config));
    }

    @Test(description = "GET /users returns the complete collection with unique ids and usernames")
    public void getAllUsersReturnsCompleteCollection() {
        Response response = usersService.getAllUsers();

        assertJsonResponse(response, 200);
        User[] users = response.as(User[].class);
        assertThat(users).hasSize(TOTAL_USERS).contains(KNOWN_USER);
        assertThat(users).extracting(User::id).doesNotHaveDuplicates();
        assertThat(users).extracting(User::username).doesNotHaveDuplicates();
    }

    @Test(description = "GET /users/{id} returns the requested user, including address and company")
    public void getUserByIdReturnsRequestedUser() {
        Response response = usersService.getUser(KNOWN_USER.id());

        assertJsonResponse(response, 200);
        assertThat(response.as(User.class)).isEqualTo(KNOWN_USER);
    }

    @DataProvider
    public Object[][] unknownUserIds() {
        return new Object[][] {{-1}, {0}, {TOTAL_USERS + 1}};
    }

    @Test(dataProvider = "unknownUserIds", description = "GET /users/{id} returns 404 for an unknown id")
    public void getUserWithUnknownIdReturnsNotFound(int unknownId) {
        Response response = usersService.getUser(unknownId);

        assertJsonResponse(response, 404);
        assertEmptyJsonObject(response);
    }

    @Test(description = "GET /users?username= returns the user with that username")
    public void filterByUsernameReturnsMatchingUser() {
        Response response = usersService.getUsersByUsername(KNOWN_USER.username());

        assertJsonResponse(response, 200);
        assertThat(response.as(User[].class)).containsExactly(KNOWN_USER);
    }

    @Test(description = "GET /users?username= returns an empty list, not 404, when nothing matches")
    public void filterByUnknownUsernameReturnsEmptyList() {
        Response response = usersService.getUsersByUsername("unknown-user");

        assertJsonResponse(response, 200);
        assertThat(response.as(User[].class)).isEmpty();
    }
}
