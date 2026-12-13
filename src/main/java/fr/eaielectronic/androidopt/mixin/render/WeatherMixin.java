package fr.eaielectronic.androidopt.mixin.render;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class WeatherMixin {
    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true, require = 0)
    private void androidopt$skip(CallbackInfo ci) {
        if (Config.active() && Config.WEATHER_OFF.get()) ci.cancel();
    }
}
