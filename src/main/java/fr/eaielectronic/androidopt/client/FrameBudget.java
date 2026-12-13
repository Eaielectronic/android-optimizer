package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.Config;

public final class FrameBudget {
    public enum Level {
        NORMAL("§a", 1.0), REDUCED("§e", 0.75), LOW("§6", 0.6), CRITICAL("§c", 0.5);

        public final String color;
        final double rangeFactor;

        Level(String color, double rangeFactor) {
            this.color = color;
            this.rangeFactor = rangeFactor;
        }
    }

    private static final int WINDOW = 16;
    private static final long REDUCED_NS = 33_000_000L;
    private static final long LOW_NS = 50_000_000L;
    private static final long CRITICAL_NS = 100_000_000L;

    private static final long[] ring = new long[WINDOW];
    private static int next;
    private static int filled;
    private static long sum;
    private static long start;

    private static volatile Level level = Level.NORMAL;
    private static volatile double rangeSq = 48.0 * 48.0;

    private FrameBudget() {}

    public static Level level() {
        return level;
    }

    public static double blockEntityRangeSq() {
        return rangeSq;
    }

    public static void begin() {
        start = System.nanoTime();
    }

    public static void end() {
        if (!Config.active()) return;
        record(System.nanoTime() - start);
        level = classify(sum / filled);
        double range = Config.BER_RANGE.get() * level.rangeFactor;
        rangeSq = range * range;
    }

    private static void record(long frameNanos) {
        sum += frameNanos - ring[next];
        ring[next] = frameNanos;
        next = (next + 1) % WINDOW;
        if (filled < WINDOW) filled++;
    }

    private static Level classify(long avgNanos) {
        if (avgNanos >= CRITICAL_NS || Thermal.critical()) return Level.CRITICAL;
        if (avgNanos >= LOW_NS) return Level.LOW;
        if (avgNanos >= REDUCED_NS || Thermal.hot() || MemoryGuard.underPressure()) return Level.REDUCED;
        return Level.NORMAL;
    }
}
