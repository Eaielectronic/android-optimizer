package fr.eaielectronic.androidopt.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SpriteContents.class)
public class TextureAtlasResolutionMixin {

    private static boolean androidopt$enabled() {
        return fr.eaielectronic.androidopt.ConfigGuard.isReady()
            && fr.eaielectronic.androidopt.OptConfig.TEXTURE_DOWNSCALE_ENABLED.get()
            && fr.eaielectronic.androidopt.AndroidDetector.IS_ANDROID;
    }

    private static boolean androidopt$canScale(FrameSize frame) {
        if (frame == null) return false;
        int fw = frame.width(), fh = frame.height();
        return fw > 16 && fh > 16 && (fw & 1) == 0 && (fh & 1) == 0;
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static NativeImage androidopt$reduceResolution(NativeImage original,
                                                           net.minecraft.resources.ResourceLocation name,
                                                           FrameSize frameSize,
                                                           NativeImage image,
                                                           net.minecraft.server.packs.resources.ResourceMetadata meta) {
        if (!androidopt$enabled() || !androidopt$canScale(frameSize)) return original;

        int newW = original.getWidth() / 2;
        int newH = original.getHeight() / 2;
        NativeImage resized = new NativeImage(original.format(), newW, newH, true);
        for (int x = 0; x < newW; x++) {
            for (int y = 0; y < newH; y++) {
                resized.setPixelRGBA(x, y, original.getPixelRGBA(x * 2, y * 2));
            }
        }
        original.close();
        return resized;
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static FrameSize androidopt$reduceFrameSize(FrameSize original,
                                                        net.minecraft.resources.ResourceLocation name,
                                                        FrameSize frameSize,
                                                        NativeImage image,
                                                        net.minecraft.server.packs.resources.ResourceMetadata meta) {
        if (!androidopt$enabled() || !androidopt$canScale(original)) return original;
        return new FrameSize(original.width() / 2, original.height() / 2);
    }
}
