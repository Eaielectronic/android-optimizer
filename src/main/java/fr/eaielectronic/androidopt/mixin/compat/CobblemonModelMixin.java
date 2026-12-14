package fr.eaielectronic.androidopt.mixin.compat;

import com.cobblemon.mod.common.client.render.models.blockbench.pose.Bone;
import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.client.LazyMap;
import fr.eaielectronic.androidopt.config.Config;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository", remap = false)
public class CobblemonModelMixin {
    @Shadow @Final @Mutable private static Map<ResourceLocation, Bone> texturedModels;
    @Shadow @Final private static List<String> modelDirectories;
    @Shadow private static Map<String, BiFunction<ResourceLocation, Resource, Object>> MODEL_FACTORIES;

    @Inject(method = "registerModels", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void androidopt$lazyModels(ResourceManager rm, CallbackInfo ci) {
        if (!Config.active() || !Config.COBBLEMON_LAZY.get()) {
            if (texturedModels instanceof LazyMap) texturedModels = new java.util.LinkedHashMap<>();
            return;
        }
        LazyMap<ResourceLocation, Bone> lazy = new LazyMap<>();
        texturedModels = lazy;
        int eager = 0;
        for (String dir : modelDirectories) {
            for (Map.Entry<String, BiFunction<ResourceLocation, Resource, Object>> f : MODEL_FACTORIES.entrySet()) {
                String ext = f.getKey();
                BiFunction<ResourceLocation, Resource, Object> func = f.getValue();
                for (Map.Entry<ResourceLocation, Resource> e : rm.listResources(dir, p -> p.getPath().endsWith(ext)).entrySet()) {
                    ResourceLocation id = e.getKey();
                    Resource res = e.getValue();
                    if (".geo.json".equals(ext)) {
                        String file = id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
                        int dot = file.lastIndexOf('.');
                        lazy.later(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), dot > 0 ? file.substring(0, dot) : file), () -> bone(func.apply(id, res)));
                    } else {
                        Object pair = func.apply(id, res);
                        if (pair != null) {
                            lazy.put((ResourceLocation) part(pair, "getFirst"), (Bone) part(pair, "getSecond"));
                            eager++;
                        }
                    }
                }
            }
        }
        AndroidOptMod.LOGGER.info("Indexed {} Cobblemon models for lazy loading ({} eager)", lazy.pending(), eager);
        ci.cancel();
    }

    private static Bone bone(Object pair) {
        return pair == null ? null : (Bone) part(pair, "getSecond");
    }

    private static Object part(Object pair, String name) {
        try {
            Method m = pair.getClass().getMethod(name);
            return m.invoke(pair);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
