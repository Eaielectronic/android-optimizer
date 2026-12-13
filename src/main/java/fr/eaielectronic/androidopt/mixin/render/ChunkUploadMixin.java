package fr.eaielectronic.androidopt.mixin.render;

import fr.eaielectronic.androidopt.client.FrameBudget;
import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;

@Mixin(SectionRenderDispatcher.class)
public class ChunkUploadMixin {
    @Shadow
    @Final
    private Queue<Runnable> toUpload;

    @Inject(method = "uploadAllPendingUploads", at = @At("HEAD"), cancellable = true, require = 0)
    private void androidopt$spread(CallbackInfo ci) {
        if (!Config.active() || !Config.UPLOAD_THROTTLE.get()) return;
        int budget = FrameBudget.uploadsPerFrame();
        Runnable task;
        while (budget-- > 0 && (task = toUpload.poll()) != null) task.run();
        ci.cancel();
    }
}
