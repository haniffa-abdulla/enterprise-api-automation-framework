package com.automation.tests;

import static com.automation.assertions.ResponseAssertions.assertJsonResponse;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.assertions.ApiAvailability;
import com.automation.config.ApiConfig;
import com.automation.models.Post;
import com.automation.services.PostService;
import com.automation.specifications.RequestSpecifications;
import com.automation.utils.JsonResource;
import io.restassured.response.Response;
import java.util.Map;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Functional behaviour of the {@code /posts} resource.
 *
 * <p>JSONPlaceholder simulates writes, so these tests check the response to each write rather than
 * expecting a later read to show the change.
 */
public class PostApiTests {

    private static final int TOTAL_POSTS = 100;

    private PostService postService;

    @BeforeClass
    public void createService() {
        ApiConfig config = ApiConfig.load();
        ApiAvailability.requireJsonPlaceholderAvailable(config);
        postService = new PostService(RequestSpecifications.json(config));
    }

    @Test(description = "GET /posts returns the complete collection with unique ids")
    public void getAllPostsReturnsCompleteCollection() {
        Response response = postService.getAllPosts();

        assertJsonResponse(response, 200);
        assertThat(response.as(Post[].class))
                .hasSize(TOTAL_POSTS)
                .extracting(Post::id)
                .doesNotHaveDuplicates();
    }

    @Test(description = "GET /posts/{id} returns the requested post")
    public void getPostByIdReturnsRequestedPost() {
        Post expected = existingPost();

        Response response = postService.getPost(expected.id());

        assertJsonResponse(response, 200);
        assertThat(response.as(Post.class)).isEqualTo(expected);
    }

    @DataProvider
    public Object[][] unknownPostIds() {
        return new Object[][] {{-1}, {0}, {TOTAL_POSTS + 1}, {99999}};
    }

    @Test(dataProvider = "unknownPostIds", description = "GET /posts/{id} returns 404 for an unknown id")
    public void getPostWithUnknownIdReturnsNotFound(int unknownId) {
        Response response = postService.getPost(unknownId);

        assertJsonResponse(response, 404);
        assertEmptyJsonObject(response);
    }

    @Test(description = "POST /posts echoes the submitted post with a generated id")
    public void createPostReturnsCreatedPost() {
        Post newPost = JsonResource.read("testdata/new-post.json", Post.class);

        Response response = postService.createPost(newPost);

        assertJsonResponse(response, 201);
        Post created = response.as(Post.class);
        assertThat(created.id()).as("generated id").isGreaterThan(TOTAL_POSTS);
        assertThat(created).isEqualTo(new Post(newPost.userId(), created.id(), newPost.title(), newPost.body()));
    }

    @Test(description = "POST /posts is simulated, so the created post cannot be fetched afterwards")
    public void createdPostIsNotPersisted() {
        Post newPost = JsonResource.read("testdata/new-post.json", Post.class);
        Response createResponse = postService.createPost(newPost);
        assertJsonResponse(createResponse, 201);

        Response response = postService.getPost(createResponse.as(Post.class).id());

        assertJsonResponse(response, 404);
    }

    @Test(description = "PUT /posts/{id} returns the full replacement and keeps the id")
    public void replacePostReturnsReplacedPost() {
        int postId = existingPost().id();
        Post replacement = JsonResource.read("testdata/replacement-post.json", Post.class);

        Response response = postService.replacePost(postId, replacement);

        assertJsonResponse(response, 200);
        assertThat(response.as(Post.class))
                .isEqualTo(new Post(replacement.userId(), postId, replacement.title(), replacement.body()));
    }

    @Test(description = "PATCH /posts/{id} changes only the submitted field")
    public void updatePostFieldsChangesOnlySubmittedField() {
        Post original = existingPost();
        String newTitle = "Patched title";

        Response response = postService.updatePostFields(original.id(), Map.of("title", newTitle));

        assertJsonResponse(response, 200);
        assertThat(response.as(Post.class))
                .isEqualTo(new Post(original.userId(), original.id(), newTitle, original.body()));
    }

    @Test(description = "DELETE /posts/{id} succeeds with an empty JSON object")
    public void deletePostReturnsEmptyObject() {
        Response response = postService.deletePost(existingPost().id());

        assertJsonResponse(response, 200);
        assertEmptyJsonObject(response);
    }

    private static Post existingPost() {
        return JsonResource.read("testdata/existing-post.json", Post.class);
    }

    private static void assertEmptyJsonObject(Response response) {
        assertThat(response.jsonPath().getMap("$")).as("response body").isEmpty();
    }
}
