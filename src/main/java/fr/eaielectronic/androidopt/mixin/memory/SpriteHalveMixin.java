package fr.eaielectronic.androidopt.mixin.memory;

import com.mojang.blaze3d.platform.NativeImage;
import fr.eaielectronic.androidopt.config.Config;
import fr.eaielectronic.androidopt.client.TextureHalver;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SpriteContents.class)
public class SpriteHalveMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static NativeImage androidopt$image(NativeImage original, ResourceLocation name, FrameSize size,
                                                NativeImage image, ResourceMetadata metadata) {
        return enabled() && TextureHalver.canHalve(name, size, original, metadata)
            ? TextureHalver.halve(original) : original;
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static FrameSize androidopt$size(FrameSize original, ResourceLocation name, FrameSize size,
                                             NativeImage image, ResourceMetadata metadata) {
        return enabled() && TextureHalver.canHalve(name, original, image, metadata)
            ? new FrameSize(original.width() / 2, original.height() / 2) : original;
    }

    private static boolean enabled() {
        return Config.active() && Config.HALVE_TEXTURES.get();
    }
}
