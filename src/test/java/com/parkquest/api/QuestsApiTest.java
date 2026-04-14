package com.parkquest.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

/**
 * Tests for GET /quests
 *
 * Backend: QuestsController — @Public, no auth required.
 * Returns an array of quest definitions with linked achievement codes.
 *
 * Response shape (per QuestsService):
 * [
 *   {
 *     "code": "string",
 *     "title": "string",
 *     "description": "string | null",
 *     "achievementCodes": ["string"]
 *   },
 *   ...
 * ]
 */
@DisplayName("GET /quests")
class QuestsApiTest extends BaseApiTest {

    @Test
    @DisplayName("returns 200 with an array")
    void getQuests_returns200_withArray() {
        baseRequest()
                .when()
                    .get("/quests")
                .then()
                    .statusCode(200)
                    .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @DisplayName("each quest has a non-blank code and title")
    void getQuests_eachItemHasCodeAndTitle() {
        baseRequest()
                .when()
                    .get("/quests")
                .then()
                    .statusCode(200)
                    .body("code", everyItem(not(emptyOrNullString())))
                    .body("title", everyItem(not(emptyOrNullString())));
    }

    @Test
    @DisplayName("returns 200 even when called with a Bearer token (public endpoint)")
    void getQuests_returnsOk_withAuthToken() {
        // Public endpoint must not reject authenticated requests
        (hasAuthToken() ? authRequest() : baseRequest())
                .when()
                    .get("/quests")
                .then()
                    .statusCode(200);
    }
}
