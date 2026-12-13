package fr.eaielectronic.androidopt.mixin.compat;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class CreateParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
        at = @At("HEAD"), cancellable = true, require = 0)
    private void androidopt$filter(ParticleOptions options, double x, double y, double z,
                                   double dx, double dy, double dz, CallbackInfo ci) {
        if (!Config.active() || !Config.CREATE_PARTICLES_OFF.get()) return;
        var key = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
        if (key != null && key.getNamespace().equals("create")) ci.cancel();
    }
}
