package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import java.util.regex.Pattern;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforgespi.language.ModFileScanData;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class ScanTrim {
    private static final Pattern UNUSED = Pattern.compile(
        "^L(org/jetbrains/annotations/|javax/annotation/|kotlin/|java/lang/(Deprecated|FunctionalInterface|SafeVarargs|annotation/)"
        + "|org/spongepowered/asm/mixin/|net/minecraft/(Methods|Fields)|com/google/errorprone/|edu/umd/|lombok/)|/relocations/oracle/truffle/");
    private static boolean done;

    private ScanTrim() {}

    @SubscribeEvent
    public static void onTitle(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof TitleScreen) trim();
    }

    @SubscribeEvent
    public static void onJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        trim();
    }

    private static void trim() {
        if (done) return;
        done = true;
        if (!Config.active()) return;
        if (Config.JAR_DEDUPE.get()) FsRegistryTrim.apply();
        if (Config.TRIM_SCAN.get()) trimScan();
    }

    private static void trimScan() {
        int classes = 0, notes = 0;
        for (ModFileScanData data : ModList.get().getAllScanData()) {
            classes += data.getClasses().size();
            data.getClasses().clear();
            int before = data.getAnnotations().size();
            data.getAnnotations().removeIf(a -> UNUSED.matcher(a.annotationType().getDescriptor()).find());
            notes += before - data.getAnnotations().size();
        }
        AndroidOptMod.LOGGER.info("Trimmed scan data: {} classes, {} annotations", classes, notes);
    }
}
