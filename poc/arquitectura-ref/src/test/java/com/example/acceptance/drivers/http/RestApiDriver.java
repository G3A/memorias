package com.example.acceptance.drivers.http;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Protocol Driver para API REST.
 * <p>
 * Traduce operaciones abstractas a llamadas HTTP concretas.
 * Podría ser reemplazado por un driver GraphQL, gRPC, etc.
 */
public class RestApiDriver {

    private static final Logger logger = LoggerFactory.getLogger(RestApiDriver.class);

    private final String baseUrl;
    private String authToken;

    public RestApiDriver(int port) {
        this.baseUrl = "http://localhost:" + port + "/api";
    }

    public void authenticate(String token) {
        this.authToken = token;
    }

    public void clearAuthentication() {
        this.authToken = null;
    }

    public HttpResponse post(String path, Map<String, Object> body) {
        logger.debug("POST {} with body: {}", path, body);

        var request = given()
                .contentType(ContentType.JSON)
                .body(body);

        if (authToken != null) {
            request.header("Authorization", "Bearer " + authToken);
        }

        Response response = request
                .when()
                .post(baseUrl + path)
                .then()
                .extract()
                .response();

        return toHttpResponse(response);
    }

    public HttpResponse get(String path) {
        logger.debug("GET {}", path);

        var request = given()
                .contentType(ContentType.JSON);

        if (authToken != null) {
            request.header("Authorization", "Bearer " + authToken);
        }

        Response response = request
                .when()
                .get(baseUrl + path)
                .then()
                .extract()
                .response();

        return toHttpResponse(response);
    }

    public HttpResponse put(String path, Map<String, Object> body) {
        logger.debug("PUT {} with body: {}", path, body);

        var request = given()
                .contentType(ContentType.JSON)
                .body(body);

        if (authToken != null) {
            request.header("Authorization", "Bearer " + authToken);
        }

        Response response = request
                .when()
                .put(baseUrl + path)
                .then()
                .extract()
                .response();

        return toHttpResponse(response);
    }

    public HttpResponse delete(String path) {
        logger.debug("DELETE {}", path);

        var request = given()
                .contentType(ContentType.JSON);

        if (authToken != null) {
            request.header("Authorization", "Bearer " + authToken);
        }

        Response response = request
                .when()
                .delete(baseUrl + path)
                .then()
                .extract()
                .response();

        return toHttpResponse(response);
    }

    private HttpResponse toHttpResponse(Response response) {
        Map<String, Object> body = response.getStatusCode() != 204
                ? response.jsonPath().getMap("$")
                : Map.of();

        Map<String, String> headers = Map.of(
                "Content-Type", response.getContentType() != null ? response.getContentType() : ""
        );

        logger.debug("Response: {} - {}", response.getStatusCode(), body);

        return new HttpResponse(response.getStatusCode(), body, headers);
    }
}
