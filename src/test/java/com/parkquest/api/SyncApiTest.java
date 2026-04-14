package com.parkquest.api;

import com.parkquest.api.testdata.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.hamcrest.Matchers.*;

/**
 * Tests for POST /sync/events
 *
 * Backend: SyncController — protected, rate-limited (20 req/min).
 * FirebaseAuthGuard resolves the authenticated user before the handler runs.
 *
 * Request body (SyncEventsDto):
 * {
 *   "events": [
 *     {
 *       "clientEventId": "uuid",      // recommended; legacy alias: "id"
 *       "eventType": "string",         // required
 *       "occurredAt": "ISO8601",       // recommended; legacy alias: "createdAt"
 *       "payload": { ... }             // required, shape depends on eventType
 *     }
 *   ]
 * }
 *
 * Known eventTypes (from SyncEventsDto):
 *   - achievement_completed  → payload: { achievementCode, completedAt, timeZoneIdentifier?, parkId? }
 *   - achievement_attempted  → payload: { achievementCode, attemptedAt, timeZoneIdentifier?, latitude?, longitude? }
 *
 * The backend normalises legacy field names (id → clientEventId, createdAt → occurredAt).
 */
@DisplayName("POST /sync/events")
class SyncApiTest extends BaseApiTest {

    @Test
    @DisplayName("returns 401 without Bearer token")
    void syncEvents_returns401_withoutToken() {
        String body = """
                {
                  "events": []
                }
                """;

        baseRequest()
                .body(body)
                .when()
                    .post("/sync/events")
                .then()
                    .statusCode(401);
    }

    @Test
    @DisplayName("empty events array is accepted with 200 or 201")
    void syncEvents_emptyArray_isAccepted() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        String body = """
                {
                  "events": []
                }
                """;

        authRequest()
                .body(body)
                .when()
                    .post("/sync/events")
                .then()
                    .statusCode(anyOf(equalTo(200), equalTo(201)));
    }

    @Test
    @DisplayName("achievement_completed event is processed successfully")
    void syncEvents_achievementCompleted_isProcessed() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        String clientEventId = UUID.randomUUID().toString();
        String now = TestData.now();
        String body = String.format("""
                {
                  "events": [
                    {
                      "clientEventId": "%s",
                      "eventType": "%s",
                      "occurredAt": "%s",
                      "payload": {
                        "achievementCode": "%s",
                        "completedAt": "%s",
                        "timeZoneIdentifier": "%s",
                        "parkId": "%s"
                      }
                    }
                  ]
                }
                """, clientEventId, TestData.EVENT_ACHIEVEMENT_COMPLETED, now,
                     TestData.ACHIEVEMENT_CHECKIN_YOSEMITE, now,
                     TestData.TZ_LA, TestData.PARK_YOSEMITE);

        authRequest()
                .body(body)
                .when()
                    .post("/sync/events")
                .then()
                    .statusCode(anyOf(equalTo(200), equalTo(201)));
    }

    @Test
    @DisplayName("achievement_attempted event is processed successfully")
    void syncEvents_achievementAttempted_isProcessed() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        String clientEventId = UUID.randomUUID().toString();
        String now = TestData.now();
        String body = String.format("""
                {
                  "events": [
                    {
                      "clientEventId": "%s",
                      "eventType": "%s",
                      "occurredAt": "%s",
                      "payload": {
                        "achievementCode": "%s",
                        "attemptedAt": "%s",
                        "timeZoneIdentifier": "%s",
                        "latitude": %s,
                        "longitude": %s
                      }
                    }
                  ]
                }
                """, clientEventId, TestData.EVENT_ACHIEVEMENT_ATTEMPTED, now,
                     TestData.ACHIEVEMENT_BRIDALVEIL_FALL, now,
                     TestData.TZ_LA, TestData.LAT_BRIDALVEIL, TestData.LON_BRIDALVEIL);

        authRequest()
                .body(body)
                .when()
                    .post("/sync/events")
                .then()
                    .statusCode(anyOf(equalTo(200), equalTo(201)));
    }

    @Test
    @DisplayName("legacy field names (id, createdAt) are accepted")
    void syncEvents_legacyFieldNames_areAccepted() {
        if (!hasAuthToken()) {
            System.out.println("[SKIP] BEARER_TOKEN not set — skipping authenticated test");
            return;
        }

        // SyncService normalises 'id' → clientEventId and 'createdAt' → occurredAt
        String legacyId = UUID.randomUUID().toString();
        String now = TestData.now();
        String body = String.format("""
                {
                  "events": [
                    {
                      "id": "%s",
                      "eventType": "%s",
                      "createdAt": "%s",
                      "payload": {
                        "achievementCode": "%s",
                        "attemptedAt": "%s"
                      }
                    }
                  ]
                }
                """, legacyId, TestData.EVENT_ACHIEVEMENT_ATTEMPTED, now,
                     TestData.ACHIEVEMENT_CHECKIN_ZION, now);

        authRequest()
                .body(body)
                .when()
                    .post("/sync/events")
                .then()
                    .statusCode(anyOf(equalTo(200), equalTo(201)));
    }

    @Test
    @DisplayName("sync with X-Guest-Id header is accepted")
    void syncEvents_withGuestIdHeader_isAccepted() {
        if (!hasAuthToken() || !hasGuestId()) {
            System.out.println("[SKIP] BEARER_TOKEN or GUEST_ID not set — skipping test");
            return;
        }

        String body = """
                {
                  "events": []
                }
                """;

        authRequestWithGuest(guestId)
                .body(body)
                .when()
                    .post("/sync/events")
                .then()
                    .statusCode(anyOf(equalTo(200), equalTo(201)));
    }
}
