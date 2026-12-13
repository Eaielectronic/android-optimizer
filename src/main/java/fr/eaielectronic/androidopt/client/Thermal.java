package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class Thermal {
    private static final int POLL_TICKS = 200;
    private static final int ZONES = 12;

    private static volatile int celsius = -1;
    private static int ticks;

    private Thermal() {}

    public static int celsius() {
        return celsius;
    }

    public static boolean hot() {
        return Config.THERMAL.get() && celsius >= Config.HEAT_WARN.get();
    }

    public static boolean critical() {
        return Config.THERMAL.get() && celsius >= Config.HEAT_CRITICAL.get();
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!Config.active() || !Config.THERMAL.get() || ++ticks < POLL_TICKS) return;
        ticks = 0;
        CompletableFuture.runAsync(Thermal::poll);
    }

    private static void poll() {
        int hottest = -1;
        for (int zone = 0; zone < ZONES; zone++) {
            hottest = Math.max(hottest, readZone(zone));
        }
        celsius = hottest;
    }

    private static int readZone(int zone) {
        try {
            int raw = Integer.parseInt(Files.readString(Path.of("/sys/class/thermal/thermal_zone" + zone + "/temp")).trim());
            int degrees = raw > 1000 ? raw / 1000 : raw;
            return degrees < 150 ? degrees : -1;
        } catch (Exception e) {
            return -1;
        }
    }
}
