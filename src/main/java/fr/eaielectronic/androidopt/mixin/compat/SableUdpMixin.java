package fr.eaielectronic.androidopt.mixin.compat;

import fr.eaielectronic.androidopt.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.ryanhcode.sable.network.packets.tcp.ClientboundSableUDPActivationPacket", remap = false)
public class SableUdpMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void androidopt$keepTcp(CallbackInfo ci) {
        if (Config.active() && Config.SABLE_FIX.get()) ci.cancel();
    }
}
