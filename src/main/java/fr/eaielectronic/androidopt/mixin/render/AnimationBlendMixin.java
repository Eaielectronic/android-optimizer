package fr.eaielectronic.androidopt.mixin.render;

import fr.eaielectronic.androidopt.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$InterpolationData")
public class AnimationBlendMixin {
    @Unique private int androidopt$tick;

    @Inject(method = "uploadInterpolatedFrame", at = @At("HEAD"), cancellable = true)
    private void androidopt$throttle(CallbackInfo ci) {
        if (!Config.active()) return;
        int every = Config.ANIMATION_BLEND.get();
        if (every == 1) return;
        if (every == 0 || ++androidopt$tick % every != 0) ci.cancel();
    }
}
