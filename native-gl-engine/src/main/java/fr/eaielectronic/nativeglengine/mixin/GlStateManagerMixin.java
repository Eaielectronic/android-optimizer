package fr.eaielectronic.nativeglengine.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import fr.eaielectronic.nativeglengine.GLInterceptorBridge;
import fr.eaielectronic.nativeglengine.NativeLib;
import fr.eaielectronic.nativeglengine.NativeEngineState;
import fr.eaielectronic.nativeglengine.NativeGLEngineMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;

@Mixin(value = GlStateManager.class, priority = 500)
public class GlStateManagerMixin {
    @Inject(method = "_texImage2D", at = @At("HEAD"), cancellable = true)
    private static void nativegl$onTexImage2D(
            int target, int level, int internalFormat,
            int width, int height, int border,
            int format, int type, IntBuffer pixels,
            CallbackInfo ci
    ) {
        if (!NativeLib.isLoaded()) return;

        if (!NativeEngineState.renderingReady) return;

        if (pixels == null) return;
        if (width < 64 || height < 64) return;
        if (width % 4 != 0 || height % 4 != 0) return;

        if (!isCompressibleFormat(internalFormat)) return;

        try {
            if (Minecraft.getInstance() == null || Minecraft.getInstance().level == null) {
                boolean accepted = GLInterceptorBridge.submitAsyncCompress(
                    target, level, internalFormat,
                    width, height, border,
                    format, type, pixels
                );
                if (accepted) {
                    ci.cancel();
                }
            }
            else {
                if (width <= 256 && height <= 256) {
                    boolean compressed = GLInterceptorBridge.compressAndUploadSync(
                        target, level, internalFormat,
                        width, height, border,
                        format, type, pixels
                    );
                    if (compressed) {
                        ci.cancel();
                    }
                }
            }
        } catch (Exception e) {
            NativeGLEngineMod.LOGGER.error("[NativeGLEngine] Erreur interception texture", e);
        }
    }

    @Inject(method = "_texSubImage2D", at = @At("HEAD"), cancellable = false)
    private static void nativegl$onTexSubImage2D(
            int target, int level, int xOffset, int yOffset,
            int width, int height, int format, int type, long pixels,
            CallbackInfo ci
    ) {
        if (NativeLib.isLoaded()) {
            GLInterceptorBridge.incrementSubImageCount();
        }
    }

    private static boolean isCompressibleFormat(int internalFormat) {
        switch (internalFormat) {
            case 0x8058:
            case 0x1908:
            case 0x8056:
            case 0x8057:

            case 0x8051:
            case 0x1907:
                return true;

            default:
                return false;
        }
    }
}
