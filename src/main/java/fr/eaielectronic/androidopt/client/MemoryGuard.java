package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class MemoryGuard {
    private static final long GC_COOLDOWN_MS = 10_000L;
    private static final long NATIVE_OVERHEAD_MB = 250;

    private static volatile boolean pressure;
    private static int ticks;
    private static long lastGc;

    private MemoryGuard() {}

    public static boolean underPressure() {
        return pressure;
    }

    public static int usagePercent() {
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        long ceiling = Math.min(rt.maxMemory(), (Config.RAM_BUDGET.get() - NATIVE_OVERHEAD_MB) * 1024 * 1024);
        return (int) (used * 100 / ceiling);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!Config.active() || !Config.WATCHDOG.get() || ++ticks < Config.GC_INTERVAL.get()) return;
        ticks = 0;
        int usage = usagePercent();
        pressure = usage >= Config.GC_SOFT.get();
        long now = System.currentTimeMillis();
        if (usage >= Config.GC_CRITICAL.get() && now - lastGc > GC_COOLDOWN_MS) {
            lastGc = now;
            AndroidOptMod.LOGGER.warn("Heap at {}%, forcing GC", usage);
            System.gc();
        }
    }
}
