package tests;

import java.util.UUID;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("api")
public class GoRestApi {

    private static final String FAKE_UUIDV7 = "01a29615-5be0-73c5-b04e-f56e28a204b8";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://gorest.co.in/public/v3";
    }


    /**
     * Checks that creating a post without a token is blocked with a 401 error.
     */
    @Test
    void missingAuthPost() {
        String payload = """
                {
                    "user_id": "00000000-0000-0000-0000-000000000000",
                    "title": "Auth Check",
                    "body": "Should fail witout token"
                }
                """;

        RestAssured
            .given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(payload)
            .when()
                .post("/posts")
            .then()
                .statusCode(401)
                .header("WWW-Authenticate" , containsStringIgnoringCase("bearer"));

    }

    /**
     * Checks that sending a fake ID or read_only flag on a new post is either rejected
     * or ignored by the server, then cleans up the test data.
     */
    @Test
    void fakeIdandReadyOnlyPost() {
        String token = System.getenv("GOREST_TOKEN");
        assertNotNull(token, "GOREST_TOKEN must be set before running this test");

        String seededUserId = null;

        try {
            String userPayload = """
                    {
                        "name": "ExampleUser",
                        "email": "qa-%s@example.com",
                        "status": "active"
                    }
                    """.formatted(UUID.randomUUID());

            Response seedResponse = RestAssured
                .given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(userPayload)
                .when()
                    .post("/users");

            if (seedResponse.statusCode() != 201) {
                throw new AssertionError(
                        "Seed POST /users failed (" + seedResponse.statusCode() + "): " + seedResponse.asPrettyString()
                );
            }

            Object seededIdObj = seedResponse.path("id");
            assertNotNull(seededIdObj, "Expected seeded user id in 201 response");
            seededUserId = seededIdObj.toString();

            String postPayload = """
                    {
                        "user_id": "%s",
                        "id": "%s",
                        "read_only": true,
                        "title": "Assignment check",
                        "body": "Server should be unaffected by fake id or read_only"
                    }
                    """.formatted(seededUserId, FAKE_UUIDV7);

            Response response = RestAssured
                .given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(postPayload)
                .when()
                    .post("/posts")
                .then()
                    .extract()
                    .response();

            int status = response.statusCode();
            if (status == 201) {
                Object createdIdObj = response.path("id");
                assertNotNull(createdIdObj, "Expected server generated post id in 201 response");
                String createdId = createdIdObj.toString();

                assertNotEquals(FAKE_UUIDV7, createdId, "Server accepted fake UUIDv7 as ID");
                assertFalse(Boolean.TRUE.equals(response.path("read_only")), "Server accepted fake read_only as true");

                RestAssured
                    .given()
                        .header("Authorization", "Bearer " + token)
                        .accept(ContentType.JSON)
                    .when()
                        .delete("/posts/" + createdId)
                    .then()
                        .statusCode(not(500));
            } else {
                assertTrue(
                        status == 400 || status == 422,
                        "Expected 400/422 or 201, got " + status + ": " + response.asString()
                );
            }
        } finally {
            if (seededUserId != null) {
                RestAssured
                    .given()
                        .header("Authorization", "Bearer " + token)
                        .accept(ContentType.JSON)
                    .when()
                        .delete("/users/" + seededUserId);
            }
        }
    }
}