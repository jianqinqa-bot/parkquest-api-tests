package com.parkquest.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

/**
 * Base class for all ParkQuest API tests.
 *
 * Configuration is read exclusively from environment variables so that no
 * credentials ever appear in source code.
 *
 * Required env vars:
 *   BASE_URL      – e.g. http://localhost:3000
 *   BEARER_TOKEN  – valid Firebase ID token (expires after 1 h)
 *
 * Optional env vars:
 *   GUEST_ID      – a local guest UUID (e.g. guest_abc123) used by identity tests
 */
public abstract class BaseApiTest {

    protected static String baseUrl;
    protected static String bearerToken;
    protected static String guestId;

    private static RequestSpecification baseSpec;
    private static RequestSpecification authSpec;

    @BeforeAll
    static void setupSuite() {
        baseUrl = requireEnv("BASE_URL");
        bearerToken = System.getenv("BEARER_TOKEN");   // nullable — tests that need it assert non-null
        guestId = System.getenv("GUEST_ID");           // nullable — only identity tests use it

        RestAssured.baseURI = baseUrl;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);

        baseSpec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();

        if (bearerToken != null && !bearerToken.isBlank()) {
            authSpec = new RequestSpecBuilder()
                    .addRequestSpecification(baseSpec)
                    .addHeader("Authorization", "Bearer " + bearerToken)
                    .build();
        } else {
            // Allows the suite to boot even without a token;
            // individual tests that call authRequest() will skip themselves.
            authSpec = baseSpec;
        }
    }

    /** Unauthenticated request specification. */
    protected static RequestSpecification baseRequest() {
        return RestAssured.given().spec(baseSpec);
    }

    /** Authenticated request specification (Bearer token). */
    protected static RequestSpecification authRequest() {
        return RestAssured.given().spec(authSpec);
    }

    /** Authenticated request with X-Guest-Id header. */
    protected static RequestSpecification authRequestWithGuest(String guestIdValue) {
        return authRequest().header("X-Guest-Id", guestIdValue);
    }

    /** Returns true when a real token is available in the environment. */
    protected static boolean hasAuthToken() {
        return bearerToken != null && !bearerToken.isBlank();
    }

    /** Returns true when a guest ID is available in the environment. */
    protected static boolean hasGuestId() {
        return guestId != null && !guestId.isBlank();
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable '" + name + "' is not set. " +
                    "See .env.example for setup instructions."
            );
        }
        return value;
    }
}
