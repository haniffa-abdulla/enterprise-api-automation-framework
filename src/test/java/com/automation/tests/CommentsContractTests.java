package com.automation.tests;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import com.automation.assertions.ApiAvailability;
import com.automation.config.ApiConfig;
import com.automation.services.CommentsService;
import com.automation.specifications.RequestSpecifications;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/** Structure of {@code /comments} responses. */
public class CommentsContractTests {

    private static final String COMMENT_LIST_SCHEMA = "schemas/comment-list-schema.json";

    private CommentsService commentsService;

    @BeforeClass
    public void createService() {
        ApiConfig config = ApiConfig.load();
        ApiAvailability.requireJsonPlaceholderAvailable(config);
        commentsService = new CommentsService(RequestSpecifications.json(config));
    }

    @Test(description = "GET /comments matches the comment list schema")
    public void commentListMatchesSchema() {
        Response response = commentsService.getAllComments();

        assertJsonResponse(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(COMMENT_LIST_SCHEMA));
    }
}
