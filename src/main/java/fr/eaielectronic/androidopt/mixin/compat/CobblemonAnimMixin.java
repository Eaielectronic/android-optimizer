package fr.eaielectronic.androidopt.mixin.compat;

import com.google.gson.Gson;
import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.client.LazyGroups;
import fr.eaielectronic.androidopt.config.Config;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.cobblemon.mod.common.client.render.models.blockbench.bedrock.animation.BedrockAnimationRepository", remap = false)
public class CobblemonAnimMixin {
    @Shadow @Final @Mutable private static Map<String, Object> animationGroups;
    @Shadow @Final private static Gson gson;

    @Inject(method = "loadAnimations", at = @At("HEAD"), require = 0, remap = false)
    private void androidopt$lazy(ResourceManager rm, List<String> dirs, CallbackInfo ci) {
        if (!Config.active() || !Config.COBBLEMON_LAZY.get()) {
            if (animationGroups instanceof LazyGroups) animationGroups = new java.util.LinkedHashMap<>();
            return;
        }
        try {
            Class<?> type = Class.forName("com.cobblemon.mod.common.client.render.models.blockbench.bedrock.animation.BedrockAnimationGroup", false, CobblemonAnimMixin.class.getClassLoader());
            animationGroups = new LazyGroups(gson, type);
        } catch (ClassNotFoundException e) {
            AndroidOptMod.LOGGER.warn("Lazy animations off: {}", e.toString());
        }
    }

    @Redirect(method = "loadAnimations", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/ResourceManager;listResources(Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Map;"), require = 0, remap = false)
    private Map<ResourceLocation, Resource> androidopt$index(ResourceManager rm, String dir, Predicate<ResourceLocation> filter) {
        Map<ResourceLocation, Resource> found = rm.listResources(dir, filter);
        if (!(animationGroups instanceof LazyGroups lazy)) return found;
        for (Map.Entry<ResourceLocation, Resource> e : found.entrySet()) {
            String path = e.getKey().getPath();
            lazy.index(path.substring(path.lastIndexOf('/') + 1).replace(".animation.json", ""), e.getValue());
        }
        return Collections.emptyMap();
    }

    @Inject(method = "loadAnimations", at = @At("RETURN"), require = 0, remap = false)
    private void androidopt$report(ResourceManager rm, List<String> dirs, CallbackInfo ci) {
        if (animationGroups instanceof LazyGroups lazy) AndroidOptMod.LOGGER.info("Indexed {} Cobblemon animation groups for lazy loading", lazy.indexed());
    }
}
