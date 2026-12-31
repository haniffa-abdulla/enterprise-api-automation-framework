package com.automation.services;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Client for the {@code /users} resource.
 *
 * <p>Methods return the raw {@link Response} so that tests can check both successful and error responses.
 */
public final class UsersService {

    private static final String USERS = "/users";
    private static final String USER_BY_ID = "/users/{id}";

    private final RequestSpecification requestSpecification;

    public UsersService(RequestSpecification requestSpecification) {
        this.requestSpecification = requestSpecification;
    }

    public Response getAllUsers() {
        return request().get(USERS);
    }

    public Response getUser(int id) {
        return request().get(USER_BY_ID, id);
    }

    public Response getUsersByUsername(String username) {
        return request().queryParam("username", username).get(USERS);
    }

    private RequestSpecification request() {
        return given().spec(requestSpecification);
    }
}
