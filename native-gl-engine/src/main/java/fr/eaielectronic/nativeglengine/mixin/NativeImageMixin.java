package fr.eaielectronic.nativeglengine.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import fr.eaielectronic.nativeglengine.NativeBufferManager;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;

@Mixin(NativeImage.class)
public class NativeImageMixin {
    @Shadow private long pixels;

    @Unique
    private ByteBuffer nativegl$offHeapBuffer = null;

    @Inject(
        method = "<init>(Lcom/mojang/blaze3d/platform/NativeImage$Format;IIZ)V",
        at = @At("RETURN")
    )
    private void androidopt$onInit(NativeImage.Format format, int width, int height, boolean useCalloc, CallbackInfo ci) {
        if (NativeBufferManager.isInitialized()) {
            long size = (long)width * (long)height * (long)format.components();
            this.nativegl$offHeapBuffer = NativeBufferManager.allocateCustom(size, "NativeImage");

            if (this.nativegl$offHeapBuffer != null) {
                if (this.pixels != 0L) {
                    MemoryUtil.nmemFree(this.pixels);
                }
                this.pixels = MemoryUtil.memAddress(this.nativegl$offHeapBuffer);
                if (useCalloc) {
                    MemoryUtil.memSet(this.pixels, 0, size);
                }
            }
        }
    }

    @Inject(method = "close", at = @At("HEAD"), cancellable = true)
    private void androidopt$onClose(CallbackInfo ci) {
        if (this.nativegl$offHeapBuffer != null) {
            NativeBufferManager.freeCustom(this.nativegl$offHeapBuffer);
            this.nativegl$offHeapBuffer = null;
            this.pixels = 0L;
            ci.cancel();
        }
    }
}
