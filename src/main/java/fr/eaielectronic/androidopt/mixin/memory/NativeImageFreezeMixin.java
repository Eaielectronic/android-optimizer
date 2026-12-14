package fr.eaielectronic.androidopt.mixin.memory;

import com.mojang.blaze3d.platform.NativeImage;
import fr.eaielectronic.androidopt.client.Freezable;
import java.nio.ByteBuffer;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.libc.LibCStdlib;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NativeImage.class)
public abstract class NativeImageFreezeMixin implements Freezable {
    @Shadow private long pixels;
    @Shadow @Final private long size;
    @Shadow @Final private boolean useStbFree;

    @Unique private volatile long androidopt$packed;
    @Unique private int androidopt$packedLen;

    @Redirect(method = "*", at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/platform/NativeImage;pixels:J",
        opcode = Opcodes.GETFIELD))
    private long androidopt$pixels(NativeImage self) {
        long p = pixels;
        if (p != 0L || androidopt$packed == 0L) return p;
        androidopt$thaw();
        return pixels;
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void androidopt$close(CallbackInfo ci) {
        synchronized (this) {
            long p = androidopt$packed;
            if (p != 0L) {
                androidopt$packed = 0L;
                MemoryUtil.nmemFree(p);
            }
        }
    }

    @Override
    public long androidopt$freeze() {
        synchronized (this) {
            long src = pixels;
            if (src == 0L || androidopt$packed != 0L || size < 256 || size > Integer.MAX_VALUE / 2) return 0L;
            int cap = (int) size + 1024;
            long buf = MemoryUtil.nmemAlloc(cap);
            if (buf == 0L) return 0L;
            Deflater d = new Deflater(Deflater.BEST_SPEED);
            int n;
            try {
                d.setInput(MemoryUtil.memByteBuffer(src, (int) size));
                d.finish();
                n = d.deflate(MemoryUtil.memByteBuffer(buf, cap));
                if (!d.finished() || n > size * 3 / 4) n = -1;
            } finally {
                d.end();
            }
            if (n <= 0) {
                MemoryUtil.nmemFree(buf);
                return 0L;
            }
            long packed = MemoryUtil.nmemRealloc(buf, n);
            androidopt$packedLen = n;
            androidopt$packed = packed == 0L ? buf : packed;
            if (useStbFree) STBImage.nstbi_image_free(src);
            else MemoryUtil.nmemFree(src);
            pixels = 0L;
            return size - n;
        }
    }

    @Unique
    private void androidopt$thaw() {
        synchronized (this) {
            long src = androidopt$packed;
            if (src == 0L) return;
            long dst = useStbFree ? LibCStdlib.nmalloc(size) : MemoryUtil.nmemAlloc(size);
            if (dst == 0L) throw new OutOfMemoryError("NativeImage thaw");
            Inflater inf = new Inflater();
            try {
                ByteBuffer out = MemoryUtil.memByteBuffer(dst, (int) size);
                inf.setInput(MemoryUtil.memByteBuffer(src, androidopt$packedLen));
                inf.inflate(out);
            } catch (DataFormatException e) {
                throw new IllegalStateException(e);
            } finally {
                inf.end();
            }
            pixels = dst;
            androidopt$packed = 0L;
            MemoryUtil.nmemFree(src);
        }
    }
}
