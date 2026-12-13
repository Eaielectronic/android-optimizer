package fr.eaielectronic.androidopt.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;

public final class TextureHalver {
    private static final int MIN_FRAME = 32;

    private TextureHalver() {}

    public static boolean canHalve(ResourceLocation name, FrameSize frame, NativeImage image, ResourceMetadata metadata) {
        if (!name.getPath().startsWith("block") && !name.getPath().startsWith("item")) return false;
        if (frame.width() < MIN_FRAME || frame.height() < MIN_FRAME) return false;
        if (frame.width() % 2 != 0 || frame.height() % 2 != 0) return false;
        if (image.getWidth() % 2 != 0 || image.getHeight() % 2 != 0) return false;
        return metadata.getSection(AnimationMetadataSection.SERIALIZER)
            .map(animation -> animation.calculateFrameSize(image.getWidth(), image.getHeight()).equals(frame))
            .orElse(true);
    }

    public static NativeImage halve(NativeImage source) {
        NativeImage result = new NativeImage(source.format(), source.getWidth() / 2, source.getHeight() / 2, true);
        for (int y = 0; y < result.getHeight(); y++) {
            for (int x = 0; x < result.getWidth(); x++) {
                result.setPixelRGBA(x, y, average(source, x * 2, y * 2));
            }
        }
        source.close();
        return result;
    }

    private static int average(NativeImage image, int x, int y) {
        int a = 0, b = 0, g = 0, r = 0;
        for (int i = 0; i < 4; i++) {
            int pixel = image.getPixelRGBA(x + (i & 1), y + (i >> 1));
            a += pixel >>> 24;
            b += pixel >> 16 & 0xFF;
            g += pixel >> 8 & 0xFF;
            r += pixel & 0xFF;
        }
        return (a / 4) << 24 | (b / 4) << 16 | (g / 4) << 8 | r / 4;
    }
}
