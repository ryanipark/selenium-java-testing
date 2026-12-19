package tests;
 
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

class PostsApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    void getReturns200() {
        given()
            .when()
                .get("/posts/1")
            .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", notNullValue());
    }

    @Test
    void createReturns201() {
        String payload = """
            {
                "title": "POST-TEST",
                "body": "rest-assured",
                "userId": 1
            }
            """;
            given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                    .post("/posts")
                .then()
                    .statusCode(201)
                    .body("title", equalTo("POST-TEST"))
                    .body("id", notNullValue());
    }

    @Test
    void getInvalidPost() {
        given()
            .when()
                .get("/posts/1237172837")
            .then()
                .statusCode(404);
    } 
}

