package fr.eaielectronic.androidopt.mixin.memory;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.renderer.SectionBufferBuilderPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SectionBufferBuilderPool.class)
public class SectionBufferMixin {
    @ModifyVariable(method = "allocate", at = @At("HEAD"), argsOnly = true, require = 0)
    private static int androidopt$limit(int count) {
        return Config.active() && Config.BUFFER_LIMIT.get() ? Math.min(count, Config.SECTION_BUFFERS.get()) : count;
    }
}
