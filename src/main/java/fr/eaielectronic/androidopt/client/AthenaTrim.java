package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import java.nio.file.Files;
import java.util.function.Function;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class AthenaTrim {
    private AthenaTrim() {}

    public static void onBaked(ModelEvent.BakingCompleted event) {
        if (!Config.active() || !Config.TRIM_SCAN.get() || !ModList.get().isLoaded("athena") || lazyModels()) return;
        try {
            Class.forName("earth.terrarium.athena.impl.loading.AthenaResourceLoader")
                .getMethod("setGetter", Function.class).invoke(null, (Object) null);
            AndroidOptMod.LOGGER.info("Released Athena blockstate cache");
        } catch (ReflectiveOperationException e) {
            AndroidOptMod.LOGGER.warn("Athena trim failed: {}", e.toString());
        }
    }

    private static boolean lazyModels() {
        if (!ModList.get().isLoaded("modernfix")) return false;
        try {
            return Files.readString(FMLPaths.CONFIGDIR.get().resolve("modernfix-mixins.properties")).contains("dynamic_resources=true");
        } catch (Exception e) {
            return false;
        }
    }
}
