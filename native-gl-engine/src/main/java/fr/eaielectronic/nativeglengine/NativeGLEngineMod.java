package fr.eaielectronic.nativeglengine;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(NativeGLEngineMod.MOD_ID)
public class NativeGLEngineMod {
    public static final String MOD_ID = "nativeglengine";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public NativeGLEngineMod(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("[NativeGLEngine] Initialisation du mod NativeGLEngine v0.1.2");

        modContainer.registerConfig(ModConfig.Type.CLIENT, NativeGLConfig.SPEC);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onClientSetup);

        NativeLib.tryLoad();
        if (NativeLib.isLoaded()) {
            GLInterceptorBridge.install();
            LOGGER.info("[NativeGLEngine] Hooks GL installés précocement");
        }

        ShaderCacheManager.init();
        LOGGER.info("[NativeGLEngine] Shader cache initialisé précocement ({} entrées en cache disque)",
            ShaderCacheManager.getDiskCacheSize());
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("[NativeGLEngine] Common setup...");

            AndroidOptBridge.init();

            if (AndroidOptBridge.isAndroidOptPresent()) {
                LOGGER.info("[NativeGLEngine] Android Optimizer détecté — mode connecté");
            } else {
                LOGGER.info("[NativeGLEngine] Android Optimizer absent — mode autonome");
            }

            String socName = AndroidOptBridge.getSocName();
            LOGGER.info("[NativeGLEngine] SoC détecté : {}", socName);
        });
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("[NativeGLEngine] Client setup...");

            RendererDetector.Renderer renderer = RendererDetector.detect();
            LOGGER.info("[NativeGLEngine] Renderer détecté : {}", renderer);

            LOGGER.info("[NativeGLEngine] Shader cache opérationnel ({} entrées en cache disque)",
                ShaderCacheManager.getDiskCacheSize());

            if (NativeLib.isLoaded()) {
                NativeMemoryBridge.init();
                LOGGER.info("[NativeGLEngine] NativeMemoryManager initialisé (VMA)");

                boolean offHeapEnabled = NativeGLConfig.OFF_HEAP_ARENA_SIZE_MB.get() > 0;
                long arenaSize = NativeGLConfig.OFF_HEAP_ARENA_SIZE_MB.get().longValue();

                if (AndroidOptBridge.isAndroidOptPresent()) {
                    offHeapEnabled = AndroidOptBridge.isOffHeapEnabled();
                    int optArenaSize = AndroidOptBridge.getOffHeapArenaSizeMB();
                    if (optArenaSize > 0) {
                        arenaSize = optArenaSize;
                    }
                }

                if (offHeapEnabled) {
                    NativeBufferManager.init(arenaSize);
                    LOGGER.info("[NativeGLEngine] OffHeapArena ({} MB) initialisée", arenaSize);
                } else {
                    LOGGER.info("[NativeGLEngine] OffHeapArena désactivée dans la configuration");
                }

                LOGGER.info("[NativeGLEngine] Hooks GL vérifiés");
            } else {
                LOGGER.warn("[NativeGLEngine] Bibliothèque native non disponible — mode Java seul");
                LOGGER.warn("[NativeGLEngine] Le shader cache et le renderer detector fonctionnent normalement");
                LOGGER.warn("[NativeGLEngine] Le memory manager et les hooks GL sont désactivés");
            }
        });
    }
}
