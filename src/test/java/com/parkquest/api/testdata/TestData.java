package com.parkquest.api.testdata;

import java.time.Instant;

/**
 * Central repository of test data constants.
 *
 * All achievement codes, park IDs, event types, and geographic coordinates
 * are sourced directly from prisma/seed.ts — they match what is inserted into
 * the database by `npx prisma db seed`.
 *
 * Dynamic values (timestamps, UUIDs) are generated at call-time so that
 * repeated test runs never produce stale or duplicate data.
 */
public final class TestData {

    private TestData() {}

    // ── Achievement codes (from prisma/seed.ts) ────────────────────────────────

    /** A real achievement that exists in every seeded database. */
    public static final String ACHIEVEMENT_CHECKIN_YOSEMITE  = "checkin_park_yosemite";
    public static final String ACHIEVEMENT_VISITOR_CENTER     = "yosemite_visitor_center";
    public static final String ACHIEVEMENT_BRIDALVEIL_FALL    = "yosemite_bridalveil_fall";
    public static final String ACHIEVEMENT_CHECKIN_ZION       = "checkin_park_zion";
    public static final String ACHIEVEMENT_CHECKIN_GRAND_CANYON = "checkin_park_grand_canyon";

    /** A code that is guaranteed NOT to exist — used to test not-found handling. */
    public static final String ACHIEVEMENT_NONEXISTENT = "does_not_exist_xyz_00000000";

    // ── Park IDs (from prisma/seed.ts) ─────────────────────────────────────────

    public static final String PARK_YOSEMITE    = "park_yosemite";
    public static final String PARK_ZION        = "park_zion";
    public static final String PARK_GRAND_CANYON = "park_grand_canyon";

    // ── Sync event types (from SyncEventsDto comments) ────────────────────────

    public static final String EVENT_ACHIEVEMENT_COMPLETED = "achievement_completed";
    public static final String EVENT_ACHIEVEMENT_ATTEMPTED = "achievement_attempted";

    // ── Geographic coordinates (Yosemite Bridalveil Fall — matches seed radius) ─

    public static final double LAT_BRIDALVEIL  = 37.7163;
    public static final double LON_BRIDALVEIL  = -119.6502;

    // ── Timezones ──────────────────────────────────────────────────────────────

    public static final String TZ_LA = "America/Los_Angeles";

    // ── Dynamic helpers ────────────────────────────────────────────────────────

    /**
     * Returns the current instant as an ISO-8601 UTC string.
     * Use this everywhere a timestamp is required so tests never embed a stale date.
     */
    public static String now() {
        return Instant.now().toString();
    }
}
