package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class FreezeMonitor {
    private static final long FREEZE_NS = 250_000_000L;
    private static final long WINDOW_NS = 60_000_000_000L;

    private static final ArrayDeque<long[]> recent = new ArrayDeque<>();
    private static long last;
    private static boolean wasPlaying;
    private static volatile int count;
    private static volatile long worstMs;

    private FreezeMonitor() {}

    public static int count() {
        return count;
    }

    public static long worstMs() {
        return worstMs;
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        long now = System.nanoTime();
        boolean playing = playing();
        if (playing && wasPlaying && last != 0L && Config.active() && Config.FREEZE_MONITOR.get()) {
            long frame = now - last;
            if (frame >= FREEZE_NS) {
                long ms = frame / 1_000_000L;
                recent.addLast(new long[]{now, ms});
                if (Config.VERBOSE.get()) AndroidOptMod.LOGGER.info("Freeze {} ms, heap {}%", ms, MemoryGuard.usagePercent());
            }
        }
        if (!playing) recent.clear();
        while (!recent.isEmpty() && now - recent.peekFirst()[0] > WINDOW_NS) recent.removeFirst();
        long worst = 0L;
        for (long[] f : recent) worst = Math.max(worst, f[1]);
        count = recent.size();
        worstMs = worst;
        wasPlaying = playing;
        last = now;
    }

    private static boolean playing() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null && mc.getOverlay() == null && !mc.isPaused()
            && (mc.screen == null || !mc.screen.isPauseScreen() && !(mc.screen instanceof ReceivingLevelScreen)
            && !(mc.screen instanceof LevelLoadingScreen));
    }
}
