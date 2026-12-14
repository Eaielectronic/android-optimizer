package fr.eaielectronic.androidopt.mixin.memory;

import com.mojang.blaze3d.platform.NativeImage;
import fr.eaielectronic.androidopt.client.Freezable;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SpriteContents.class)
public abstract class SpriteFreezeMixin implements Freezable {
    @Shadow public NativeImage[] byMipLevel;
    @Shadow @Final private NativeImage originalImage;

    @Shadow public abstract int width();

    @Shadow public abstract int height();

    @Override
    public long androidopt$freeze() {
        if (originalImage.getWidth() != width() || originalImage.getHeight() != height()) return 0L;
        long saved = 0L;
        for (NativeImage image : byMipLevel) saved += ((Freezable) (Object) image).androidopt$freeze();
        return saved;
    }
}
