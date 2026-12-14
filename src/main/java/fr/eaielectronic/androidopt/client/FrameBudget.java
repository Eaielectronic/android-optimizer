package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;

public final class FrameBudget {
    public enum Level {
        NORMAL("§a", 1.0, 1.0), REDUCED("§e", 0.75, 0.75), LOW("§6", 0.6, 0.5), CRITICAL("§c", 0.5, 0.25);

        public final String color;
        final double rangeFactor;
        final double uploadFactor;

        Level(String color, double rangeFactor, double uploadFactor) {
            this.color = color;
            this.rangeFactor = rangeFactor;
            this.uploadFactor = uploadFactor;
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
    private static volatile int uploads = 4;

    private FrameBudget() {}

    public static Level level() {
        return level;
    }

    public static double blockEntityRangeSq() {
        return rangeSq;
    }

    public static int uploadsPerFrame() {
        return uploads;
    }

    public static long averageMs() {
        return filled == 0 ? 0 : sum / filled / 1_000_000L;
    }

    public static void begin() {
        start = System.nanoTime();
    }

    public static void end() {
        if (!Config.active()) return;
        long frame = System.nanoTime() - start;
        record(frame);
        Level next = classify(sum / filled);
        if (next != level && Config.VERBOSE.get()) AndroidOptMod.LOGGER.info("Load level {} -> {}", level, next);
        level = next;
        double range = Config.BER_RANGE.get() * next.rangeFactor;
        rangeSq = range * range;
        uploads = Math.max(1, (int) Math.round(Config.UPLOADS_PER_FRAME.get() * next.uploadFactor));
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
