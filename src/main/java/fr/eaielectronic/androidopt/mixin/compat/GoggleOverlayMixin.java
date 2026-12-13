package fr.eaielectronic.androidopt.mixin.compat;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer", remap = false)
public class GoggleOverlayMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void androidopt$cull(GuiGraphics graphics, DeltaTracker tracker, CallbackInfo ci) {
        if (!Config.active() || !Config.GOGGLE_CULL.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.hitResult instanceof BlockHitResult hit)) return;
        double range = Config.GOGGLE_RANGE.get();
        if (mc.player.blockPosition().distSqr(hit.getBlockPos()) > range * range) ci.cancel();
    }
}
