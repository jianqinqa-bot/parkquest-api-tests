package com.parkquest.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

/**
 * Tests for POST /identity/claim-guest
 *
 * Backend: IdentityController — protected + requires X-Guest-Id header.
 * FirebaseAuthGuard resolves the authenticated user; the guestId is read
 * from the X-Guest-Id header by AuthMiddleware.
 *
 * Request body (ClaimGuestDto — all fields optional):
 * {
 *   "mergeLocalData": boolean  // optional, not currently used by backend
 * }
 *
 * Response shape:
 * {
 *   "result": "CLAIMED" | "CONFLICT",
 *   "guestBinding": {
 *     "guestId": "string",
 *     "status": "BOUND_TO_CURRENT_USER" | "BOUND_TO_OTHER_USER" | ...,
 *     "boundUserId": "string | null",
 *     "resolution": "RESTORE" | "CONFLICT" | ...
 *   }
 * }
 *
 * HTTP status codes:
 *   200 — CLAIMED (or idempotent ALREADY_BOUND normalised to CLAIMED)
 *   401 — missing / invalid Bearer token
 *   401 — missing X-Guest-Id header (controller throws UnauthorizedException)
 *   409 — guestId already bound to a different appUserId
 */
@DisplayName("POST /identity/claim-guest")
class IdentityApiTest extends BaseApiTest {

    @Test
    @DisplayName("returns 401 without Bearer token")
    void claimGuest_returns401_withoutToken() {
        baseRequest()
                .header("X-Guest-Id", "guest_test-00000000-0000-0000-0000-000000000001")
                .body("{}")
                .when()
                    .post("/identity/claim-guest")
                .then()
                    .statusCode(401);
    }

    @Test
    @DisplayName("returns 401 with token but without X-Guest-Id header")
    void claimGuest_returns401_missingGuestIdHeader() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        // Controller explicitly throws UnauthorizedException when guestId is absent
        authRequest()
                .body("{}")
                .when()
                    .post("/identity/claim-guest")
                .then()
                    .statusCode(401);
    }

    @Test
    @DisplayName("returns 200 CLAIMED with valid token and X-Guest-Id")
    void claimGuest_returns200_claimed() {
        if (!hasAuthToken() || !hasGuestId()) {
            System.out.println("[SKIP] BEARER_TOKEN or GUEST_ID not set — skipping test");
            return;
        }

        // This test is idempotent: if the guest is already bound to the same user
        // the backend normalises ALREADY_BOUND → CLAIMED and returns 200.
        String body = """
                {
                  "mergeLocalData": false
                }
                """;

        authRequestWithGuest(guestId)
                .body(body)
                .when()
                    .post("/identity/claim-guest")
                .then()
                    .statusCode(200)
                    .body("result", equalTo("CLAIMED"))
                    .body("guestBinding", notNullValue())
                    .body("guestBinding.guestId", equalTo(guestId));
    }

    @Test
    @DisplayName("response guestBinding contains status and resolution fields")
    void claimGuest_responseContainsBindingFields() {
        if (!hasAuthToken() || !hasGuestId()) {
            System.out.println("[SKIP] BEARER_TOKEN or GUEST_ID not set — skipping test");
            return;
        }

        authRequestWithGuest(guestId)
                .body("{}")
                .when()
                    .post("/identity/claim-guest")
                .then()
                    .statusCode(200)
                    .body("guestBinding.status", not(emptyOrNullString()))
                    .body("guestBinding.resolution", not(emptyOrNullString()));
    }
}
