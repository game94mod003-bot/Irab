package com.nexora.gameboost;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class BoosterReadinessTest {
    private static final long GIB = 1024L * 1024L * 1024L;

    private GameBoosterManager.Snapshot snapshot(int thermal, long ram, boolean lowMemory,
                                                  int battery, int batteryTemp, boolean saver) {
        return new GameBoosterManager.Snapshot(6L * GIB, ram, lowMemory, thermal,
                battery, batteryTemp, 2, saver, false, 60f, 120f, 1080, 2340,
                "Wi‑Fi", true, 100000, 20000);
    }

    @Test public void healthyDeviceHasFullReadiness() {
        assertEquals(100, BoosterReadiness.score(snapshot(0, 3L * GIB, false, 80, 350, false)));
    }

    @Test public void thermalAndMemoryPressureReduceReadiness() {
        int healthy = BoosterReadiness.score(snapshot(0, 3L * GIB, false, 80, 350, false));
        int pressured = BoosterReadiness.score(snapshot(3, 256L * 1024L * 1024L, true, 80, 350, false));
        assertTrue(pressured < healthy);
        assertTrue(pressured >= 0);
    }

    @Test public void scoreIsClampedAndUnknownTelemetryDoesNotCrash() {
        int score = BoosterReadiness.score(snapshot(6, 1L, true, 0, 900, true));
        assertEquals(0, score);
        assertEquals(0, BoosterReadiness.score(null));
        assertEquals("اول گوشی را خنک/آزاد کن", BoosterReadiness.title(score));
    }
}
