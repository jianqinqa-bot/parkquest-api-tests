package com.parkquest.api;

import com.parkquest.api.testdata.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

/**
 * Tests for GET /achievements and POST /achievements/attempt
 *
 * Backend: AchievementsController
 *
 * GET /achievements — @Public, returns active achievement definitions.
 * Response shape (per AchievementsService.getActiveAchievements):
 * [
 *   {
 *     "code": "string",
 *     "title": "string",
 *     "description": "string | null",
 *     "category": "string",
 *     "points": number,
 *     "parkId": "string | null",
 *     "tier": "string | null",
 *     "actionType": "string",
 *     "validationType": "string",
 *     "latitude": number | null,
 *     "longitude": number | null,
 *     "radiusMeters": number | null,
 *     "softFailThreshold": number | null,
 *     "sortOrder": number,
 *     "isHidden": boolean
 *   }
 * ]
 *
 * POST /achievements/attempt — Protected, logs an attempt for the authenticated user.
 * Request body (AchievementAttemptDto):
 * {
 *   "achievementCode": "string",   // required
 *   "attemptedAt": "ISO8601",      // required
 *   "timeZoneIdentifier": "string" // optional
 *   "latitude": number,            // optional
 *   "longitude": number            // optional
 * }
 * Response shape (success):
 * {
 *   "success": boolean,
 *   "completionAwarded": boolean,
 *   "attemptCountToday": number,
 *   "messageKey": "string"
 * }
 */
@DisplayName("Achievements API")
class AchievementsApiTest extends BaseApiTest {

    // ── GET /achievements ──────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /achievements — returns 200 with array")
    void getAchievements_returns200_withArray() {
        baseRequest()
                .when()
                    .get("/achievements")
                .then()
                    .statusCode(200)
                    .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @DisplayName("GET /achievements — each item has required fields")
    void getAchievements_eachItemHasRequiredFields() {
        baseRequest()
                .when()
                    .get("/achievements")
                .then()
                    .statusCode(200)
                    .body("code", everyItem(not(emptyOrNullString())))
                    .body("title", everyItem(not(emptyOrNullString())))
                    .body("category", everyItem(not(emptyOrNullString())))
                    .body("actionType", everyItem(not(emptyOrNullString())))
                    .body("points", everyItem(notNullValue()));
    }

    @Test
    @DisplayName("GET /achievements — accessible without auth token (public endpoint)")
    void getAchievements_publicEndpoint_noTokenNeeded() {
        baseRequest()
                .when()
                    .get("/achievements")
                .then()
                    .statusCode(200);
    }

    // ── POST /achievements/attempt ─────────────────────────────────────────────

    @Test
    @DisplayName("POST /achievements/attempt — 401 without Bearer token")
    void attemptAchievement_returns401_withoutToken() {
        String body = String.format("""
                {
                  "achievementCode": "%s",
                  "attemptedAt": "%s",
                  "timeZoneIdentifier": "%s"
                }
                """, TestData.ACHIEVEMENT_CHECKIN_YOSEMITE, TestData.now(), TestData.TZ_LA);

        baseRequest()
                .body(body)
                .when()
                    .post("/achievements/attempt")
                .then()
                    .statusCode(401);
    }

    @Test
    @DisplayName("POST /achievements/attempt — happy path with valid token")
    void attemptAchievement_returns200_withValidToken() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        String body = String.format("""
                {
                  "achievementCode": "%s",
                  "attemptedAt": "%s",
                  "timeZoneIdentifier": "%s",
                  "latitude": %s,
                  "longitude": %s
                }
                """, TestData.ACHIEVEMENT_BRIDALVEIL_FALL, TestData.now(), TestData.TZ_LA,
                     TestData.LAT_BRIDALVEIL, TestData.LON_BRIDALVEIL);

        authRequest()
                .body(body)
                .when()
                    .post("/achievements/attempt")
                .then()
                    .statusCode(200)
                    .body("success", notNullValue())
                    .body("completionAwarded", notNullValue())
                    .body("attemptCountToday", notNullValue())
                    .body("messageKey", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("POST /achievements/attempt — unknown achievementCode returns success=false")
    void attemptAchievement_unknownCode_returnsSuccessFalse() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        String body = String.format("""
                {
                  "achievementCode": "%s",
                  "attemptedAt": "%s"
                }
                """, TestData.ACHIEVEMENT_NONEXISTENT, TestData.now());

        authRequest()
                .body(body)
                .when()
                    .post("/achievements/attempt")
                .then()
                    .statusCode(200)
                    .body("success", equalTo(false))
                    .body("messageKey", equalTo("achievement_not_found"));
    }
}
