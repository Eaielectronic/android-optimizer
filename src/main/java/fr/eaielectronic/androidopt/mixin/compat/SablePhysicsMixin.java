package fr.eaielectronic.androidopt.mixin.compat;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.ryanhcode.sable.physics.impl.rapier.Rapier3D", remap = false)
public class SablePhysicsMixin {
    @Inject(method = "initialize", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void androidopt$skipOnRemote(CallbackInfo ci) {
        if (Config.active() && Config.SABLE_FIX.get() && Minecraft.getInstance().getCurrentServer() != null) ci.cancel();
    }
}
