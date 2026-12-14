package fr.eaielectronic.androidopt.mixin.compat;

import com.cobblemon.mod.common.client.render.models.blockbench.pose.Bone;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;
import fr.eaielectronic.androidopt.client.LazyMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.cobblemon.mod.common.client.render.VaryingRenderableResolver", remap = false)
public abstract class CobblemonResolverMixin {
    @Shadow @Final @Mutable private Map<ResourceLocation, Bone> models;
    @Shadow @Final private Map<Object, Object> posers;

    @Shadow public abstract void setRepository(VaryingModelRepository repository);

    @Inject(method = "initialize", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void androidopt$share(VaryingModelRepository repository, CallbackInfo ci) {
        Map<ResourceLocation, Bone> all = repository.getTexturedModels();
        if (!(all instanceof LazyMap)) return;
        setRepository(repository);
        posers.clear();
        models = all;
        ci.cancel();
    }
}
