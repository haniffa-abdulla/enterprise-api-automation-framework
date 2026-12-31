package com.automation.tests;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import com.automation.assertions.ApiAvailability;
import com.automation.config.ApiConfig;
import com.automation.services.UsersService;
import com.automation.specifications.RequestSpecifications;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/** Structure of {@code /users} responses. */
public class UsersContractTests {

    private static final String USER_LIST_SCHEMA = "schemas/user-list-schema.json";

    private UsersService usersService;

    @BeforeClass
    public void createService() {
        ApiConfig config = ApiConfig.load();
        ApiAvailability.requireJsonPlaceholderAvailable(config);
        usersService = new UsersService(RequestSpecifications.json(config));
    }

    @Test(description = "GET /users matches the user list schema")
    public void userListMatchesSchema() {
        Response response = usersService.getAllUsers();

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(USER_LIST_SCHEMA));
    }
}
