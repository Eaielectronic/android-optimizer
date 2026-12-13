package fr.eaielectronic.androidopt.mixin.render;

import fr.eaielectronic.androidopt.client.FrameBudget;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class FrameTimeMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"), require = 0)
    private void androidopt$begin(CallbackInfo ci) {
        FrameBudget.begin();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"), require = 0)
    private void androidopt$end(CallbackInfo ci) {
        FrameBudget.end();
    }
}
