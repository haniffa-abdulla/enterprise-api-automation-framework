package com.automation.tests;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.assertions.ApiAvailability;
import com.automation.config.ApiConfig;
import com.automation.models.Post;
import com.automation.services.PostService;
import com.automation.specifications.RequestSpecifications;
import com.automation.utils.JsonResource;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/** Structure of {@code /posts} responses: JSON schemas and headers. */
public class PostContractTests {

    private static final String POST_SCHEMA = "schemas/post-schema.json";
    private static final String POST_LIST_SCHEMA = "schemas/post-list-schema.json";

    private PostService postService;

    @BeforeClass
    public void createService() {
        ApiConfig config = ApiConfig.load();
        ApiAvailability.requireJsonPlaceholderAvailable(config);
        postService = new PostService(RequestSpecifications.json(config));
    }

    @Test(description = "GET /posts matches the post list schema")
    public void postListMatchesSchema() {
        Response response = postService.getAllPosts();

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(POST_LIST_SCHEMA));
    }

    @Test(description = "GET /posts/{id} matches the post schema")
    public void singlePostMatchesSchema() {
        Response response = postService.getPost(1);

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(POST_SCHEMA));
    }

    @Test(description = "POST /posts returns a body that matches the post schema")
    public void createdPostMatchesSchema() {
        Response response = postService.createPost(newPost());

        assertJsonResponse(response, 201);
        response.then().body(matchesJsonSchemaInClasspath(POST_SCHEMA));
    }

    @Test(description = "GET /posts/{id} returns the expected content headers")
    public void singlePostHasExpectedHeaders() {
        Response response = postService.getPost(1);

        assertThat(response.header("Content-Type")).isEqualToIgnoringCase("application/json; charset=utf-8");
        assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
    }

    @Test(description = "POST /posts returns a Location header that points to the created post")
    public void createdPostHasLocationHeader() {
        Response response = postService.createPost(newPost());

        assertJsonResponse(response, 201);
        int createdId = response.as(Post.class).id();
        assertThat(response.header("Location")).endsWith("/posts/" + createdId);
    }

    private static Post newPost() {
        return JsonResource.read("testdata/new-post.json", Post.class);
    }
}
