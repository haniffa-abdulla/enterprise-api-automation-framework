package com.automation.services;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Client for the {@code /comments} resource.
 *
 * <p>Methods return the raw {@link Response} so that tests can check both successful and error responses.
 */
public final class CommentsService {

    private static final String COMMENTS = "/comments";
    private static final String COMMENT_BY_ID = "/comments/{id}";

    private final RequestSpecification requestSpecification;

    public CommentsService(RequestSpecification requestSpecification) {
        this.requestSpecification = requestSpecification;
    }

    public Response getAllComments() {
        return request().get(COMMENTS);
    }

    public Response getComment(int id) {
        return request().get(COMMENT_BY_ID, id);
    }

    public Response getCommentsByPostId(int postId) {
        return request().queryParam("postId", postId).get(COMMENTS);
    }

    public Response getCommentsByEmail(String email) {
        return request().queryParam("email", email).get(COMMENTS);
    }

    private RequestSpecification request() {
        return given().spec(requestSpecification);
    }
}
