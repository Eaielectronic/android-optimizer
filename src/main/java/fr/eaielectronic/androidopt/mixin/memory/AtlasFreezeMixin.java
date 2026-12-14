package fr.eaielectronic.androidopt.mixin.memory;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.client.Freezable;
import fr.eaielectronic.androidopt.config.Config;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class AtlasFreezeMixin {
    @Shadow private List<SpriteContents> sprites;
    @Shadow @Final private ResourceLocation location;

    @Inject(method = "upload", at = @At("TAIL"))
    private void androidopt$freeze(SpriteLoader.Preparations preparations, CallbackInfo ci) {
        if (!Config.active() || !Config.FREEZE_TEXTURES.get()) return;
        long saved = 0L;
        for (SpriteContents s : sprites) saved += ((Freezable) s).androidopt$freeze();
        AndroidOptMod.LOGGER.info("Froze {} KB of {} sprites", saved >> 10, location);
    }
}
