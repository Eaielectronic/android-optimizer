package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;

public final class FreezeMonitor {
    private static final long FREEZE_NS = 250_000_000L;

    private static volatile int count;
    private static volatile long worstMs;

    private FreezeMonitor() {}

    public static int count() {
        return count;
    }

    public static long worstMs() {
        return worstMs;
    }

    static void onFrame(long frameNanos) {
        if (frameNanos < FREEZE_NS || !Config.FREEZE_MONITOR.get()) return;
        long ms = frameNanos / 1_000_000L;
        count++;
        worstMs = Math.max(worstMs, ms);
        if (Config.VERBOSE.get()) {
            AndroidOptMod.LOGGER.info("Freeze {} ms, heap {}%", ms, MemoryGuard.usagePercent());
        }
    }
}
