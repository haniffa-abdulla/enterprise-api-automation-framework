package com.automation.services;

import static io.restassured.RestAssured.given;

import com.automation.models.Post;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/**
 * Client for the {@code /posts} resource.
 *
 * <p>Methods return the raw {@link Response} so that tests can check both successful and error responses.
 */
public final class PostService {

    private static final String POSTS = "/posts";
    private static final String POST_BY_ID = "/posts/{id}";

    private final RequestSpecification requestSpecification;

    public PostService(RequestSpecification requestSpecification) {
        this.requestSpecification = requestSpecification;
    }

    public Response getAllPosts() {
        return request().get(POSTS);
    }

    public Response getPost(int id) {
        return request().get(POST_BY_ID, id);
    }

    public Response createPost(Post post) {
        return request().body(post).post(POSTS);
    }

    public Response replacePost(int id, Post post) {
        return request().body(post).put(POST_BY_ID, id);
    }

    /** Sends only the given fields, which is what distinguishes PATCH from PUT. */
    public Response updatePostFields(int id, Map<String, Object> fields) {
        return request().body(fields).patch(POST_BY_ID, id);
    }

    public Response deletePost(int id) {
        return request().delete(POST_BY_ID, id);
    }

    private RequestSpecification request() {
        return given().spec(requestSpecification);
    }
}
