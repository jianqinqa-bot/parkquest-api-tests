package com.parkquest.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

/**
 * Tests for GET /health
 *
 * Backend: HealthController (Public — no auth required)
 * Expected response: { "status": "ok" }
 */
@DisplayName("GET /health")
class HealthApiTest extends BaseApiTest {

    @Test
    @DisplayName("returns 200 with status=ok")
    void health_returns200_withStatusOk() {
        baseRequest()
                .when()
                    .get("/health")
                .then()
                    .statusCode(200)
                    .body("status", equalTo("ok"));
    }

    @Test
    @DisplayName("returns JSON content-type")
    void health_returnsJsonContentType() {
        baseRequest()
                .when()
                    .get("/health")
                .then()
                    .statusCode(200)
                    .contentType(containsString("application/json"));
    }
}
