package com.parkquest.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

/**
 * Tests for GET /me/bootstrap
 *
 * Backend: MeController — protected, requires Bearer token.
 * FirebaseAuthGuard resolves the Firebase UID → appUser before the handler runs.
 *
 * Response shape (MeService.getBootstrap):
 * {
 *   "user": {
 *     "id": "string",
 *     "isAuthenticated": true,
 *     "displayName": "string | null",
 *     "avatarUrl": "string | null"
 *   },
 *   "guestBinding": {
 *     "guestId": "string | null",
 *     "status": "NO_GUEST_CONTEXT" | "UNBOUND" | "BOUND_TO_CURRENT_USER" | "BOUND_TO_OTHER_USER",
 *     "boundUserId": "string | null",
 *     "resolution": "NONE" | "CLAIMABLE" | "RESTORE" | "CONFLICT"
 *   } | null,
 *   "checkIns": [...],
 *   "trophies": [...],
 *   "achievementStatus": { ... }
 * }
 */
@DisplayName("GET /me/bootstrap")
class MeApiTest extends BaseApiTest {

    @Test
    @DisplayName("returns 401 without Bearer token")
    void bootstrap_returns401_withoutToken() {
        baseRequest()
                .when()
                    .get("/me/bootstrap")
                .then()
                    .statusCode(401);
    }

    @Test
    @DisplayName("returns 200 with valid Bearer token")
    void bootstrap_returns200_withValidToken() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        authRequest()
                .when()
                    .get("/me/bootstrap")
                .then()
                    .statusCode(200)
                    .body("user", notNullValue())
                    .body("user.id", not(emptyOrNullString()))
                    .body("user.isAuthenticated", equalTo(true));
    }

    @Test
    @DisplayName("response contains checkIns and trophies arrays")
    void bootstrap_responseContainsGameStateArrays() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        authRequest()
                .when()
                    .get("/me/bootstrap")
                .then()
                    .statusCode(200)
                    .body("checkIns", notNullValue())
                    .body("trophies", notNullValue())
                    .body("achievementStatus", notNullValue());
    }

    @Test
    @DisplayName("guestBinding is null when X-Guest-Id header is absent")
    void bootstrap_guestBinding_nullWithoutGuestIdHeader() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        // When no X-Guest-Id header is sent, IdentityService.evaluateGuestBinding
        // returns status=NO_GUEST_CONTEXT and guestId=null.
        authRequest()
                .when()
                    .get("/me/bootstrap")
                .then()
                    .statusCode(200)
                    .body("guestBinding.status", equalTo("NO_GUEST_CONTEXT"));
    }

    @Test
    @DisplayName("guestBinding is populated when X-Guest-Id header is present")
    void bootstrap_guestBinding_populatedWithGuestIdHeader() {
        if (!hasAuthToken() || !hasGuestId()) {
            System.out.println("[SKIP] BEARER_TOKEN or GUEST_ID not set — skipping test");
            return;
        }

        authRequestWithGuest(guestId)
                .when()
                    .get("/me/bootstrap")
                .then()
                    .statusCode(200)
                    .body("guestBinding.guestId", equalTo(guestId))
                    .body("guestBinding.status", not(emptyOrNullString()))
                    .body("guestBinding.resolution", not(emptyOrNullString()));
    }
}
