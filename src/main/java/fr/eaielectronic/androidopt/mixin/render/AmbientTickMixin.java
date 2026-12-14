package fr.eaielectronic.androidopt.mixin.render;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class AmbientTickMixin {
    @Unique private int androidopt$tick;

    @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
    private void androidopt$throttle(int x, int y, int z, CallbackInfo ci) {
        if (!Config.active()) return;
        int every = Config.AMBIENT_TICKS.get();
        if (every > 1 && ++androidopt$tick % every != 0) ci.cancel();
    }
}
