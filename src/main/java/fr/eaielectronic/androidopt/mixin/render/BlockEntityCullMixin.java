package fr.eaielectronic.androidopt.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.eaielectronic.androidopt.client.FrameBudget;
import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityCullMixin {
    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
        at = @At("HEAD"), cancellable = true, require = 0)
    private <E extends BlockEntity> void androidopt$cull(E be, float partial, PoseStack stack,
                                                         MultiBufferSource buffers, CallbackInfo ci) {
        if (!Config.active() || !Config.BER_CULL.get()) return;
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (be.getBlockPos().distToCenterSqr(camera) > FrameBudget.blockEntityRangeSq()) ci.cancel();
    }
}
