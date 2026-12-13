package fr.eaielectronic.androidopt.mixin;

import fr.eaielectronic.androidopt.ConfigGuard;
import fr.eaielectronic.androidopt.OptConfig;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MinecraftServer.class, remap = true)
public class AsyncSaveWorldMixin {
    @Inject(method = "saveEverything", at = @At("HEAD"), cancellable = true)
    private void androidopt$asyncSaveWorld(boolean suppressLog, boolean flush, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (!ConfigGuard.isReady() || !ConfigGuard.getBool(OptConfig.ASYNC_WORLD_SAVE, true)) {
            return;
        }

        if (Thread.currentThread().getName().startsWith("AsyncWorldSave")) {
            return;
        }

        if (flush || force) {
            return;
        }

        MinecraftServer server = (MinecraftServer) (Object) this;

        Thread asyncSaveThread = new Thread(() -> {
            try {
                server.saveEverything(suppressLog, flush, force);
                fr.eaielectronic.androidopt.AndroidOptMod.LOGGER.info("[AndroidOpt] Sauvegarde asynchrone du monde terminée avec succès.");
            } catch (Exception e) {
                fr.eaielectronic.androidopt.AndroidOptMod.LOGGER.error("[AndroidOpt] Erreur mineure (CME) lors de la sauvegarde asynchrone du monde.", e);
            }
        }, "AsyncWorldSave-" + System.currentTimeMillis());

        asyncSaveThread.setPriority(Thread.MIN_PRIORITY);
        asyncSaveThread.start();

        cir.setReturnValue(true);
    }
}
