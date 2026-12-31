package com.automation.tests;

import static com.automation.assertions.ResponseAssertions.assertEmptyJsonObject;
import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.assertions.ApiAvailability;
import com.automation.config.ApiConfig;
import com.automation.models.Comment;
import com.automation.services.CommentsService;
import com.automation.specifications.RequestSpecifications;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Functional behaviour of the {@code /comments} resource. */
public class CommentsApiTests {

    private static final int TOTAL_COMMENTS = 500;

    private static final Comment KNOWN_COMMENT = new Comment(
            1,
            1,
            "id labore ex et quam laborum",
            "Eliseo@gardner.biz",
            "laudantium enim quasi est quidem magnam voluptate ipsam eos\n"
                    + "tempora quo necessitatibus\n"
                    + "dolor quam autem quasi\n"
                    + "reiciendis et nam sapiente accusantium");

    private CommentsService commentsService;

    @BeforeClass
    public void createService() {
        ApiConfig config = ApiConfig.load();
        ApiAvailability.requireJsonPlaceholderAvailable(config);
        commentsService = new CommentsService(RequestSpecifications.json(config));
    }

    @Test(description = "GET /comments returns the complete collection with unique ids")
    public void getAllCommentsReturnsCompleteCollection() {
        Response response = commentsService.getAllComments();

        assertJsonResponse(response, 200);
        assertThat(response.as(Comment[].class))
                .hasSize(TOTAL_COMMENTS)
                .contains(KNOWN_COMMENT)
                .extracting(Comment::id)
                .doesNotHaveDuplicates();
    }

    @Test(description = "GET /comments/{id} returns the requested comment")
    public void getCommentByIdReturnsRequestedComment() {
        Response response = commentsService.getComment(KNOWN_COMMENT.id());

        assertJsonResponse(response, 200);
        assertThat(response.as(Comment.class)).isEqualTo(KNOWN_COMMENT);
    }

    @DataProvider
    public Object[][] unknownCommentIds() {
        return new Object[][] {{-1}, {0}, {TOTAL_COMMENTS + 1}};
    }

    @Test(dataProvider = "unknownCommentIds", description = "GET /comments/{id} returns 404 for an unknown id")
    public void getCommentWithUnknownIdReturnsNotFound(int unknownId) {
        Response response = commentsService.getComment(unknownId);

        assertJsonResponse(response, 404);
        assertEmptyJsonObject(response);
    }

    @Test(description = "GET /comments?postId= returns only the comments on that post")
    public void filterByPostIdReturnsOnlyCommentsOnThatPost() {
        int postId = 2;

        Response response = commentsService.getCommentsByPostId(postId);

        assertJsonResponse(response, 200);
        Comment[] comments = response.as(Comment[].class);
        assertThat(comments).extracting(Comment::id).containsExactlyInAnyOrder(6, 7, 8, 9, 10);
        assertThat(comments).extracting(Comment::postId).containsOnly(postId);
    }

    @Test(description = "GET /comments?email= returns the comment written with that email")
    public void filterByEmailReturnsMatchingComment() {
        Response response = commentsService.getCommentsByEmail(KNOWN_COMMENT.email());

        assertJsonResponse(response, 200);
        assertThat(response.as(Comment[].class)).containsExactly(KNOWN_COMMENT);
    }

    @Test(description = "GET /comments?postId= returns an empty list, not 404, when nothing matches")
    public void filterByUnknownPostIdReturnsEmptyList() {
        Response response = commentsService.getCommentsByPostId(99999);

        assertJsonResponse(response, 200);
        assertThat(response.as(Comment[].class)).isEmpty();
    }

    @Test(description = "GET /comments?email= returns an empty list, not 404, when nothing matches")
    public void filterByUnknownEmailReturnsEmptyList() {
        Response response = commentsService.getCommentsByEmail("nobody@example.com");

        assertJsonResponse(response, 200);
        assertThat(response.as(Comment[].class)).isEmpty();
    }
}
