package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.OptConfig;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public class RenderOptimizer {
    public static void apply(FMLClientSetupEvent event) {
        if (!OptConfig.isActive() || !OptConfig.RENDER_OPTS.get()) return;

        event.enqueueWork(() -> {
            Minecraft mc   = Minecraft.getInstance();
            Options   opts = mc.options;

            int rd = OptConfig.RENDER_DISTANCE.get();
            if (rd > 0 && opts.renderDistance().get() > rd)
                opts.renderDistance().set(rd);

            if (rd > 0 && opts.simulationDistance().get() > rd + 1)
                opts.simulationDistance().set(rd + 1);

            if (OptConfig.MINIMAL_PARTICLES.get())
                opts.particles().set(ParticleStatus.MINIMAL);

            if (OptConfig.DISABLE_CLOUDS.get())
                opts.cloudStatus().set(CloudStatus.OFF);

            opts.biomeBlendRadius().set(0);

            if (OptConfig.DISABLE_AMBIENT_OCCLUSION.get())
                opts.ambientOcclusion().set(false);

            if (OptConfig.DISABLE_ENTITY_SHADOWS.get())
                opts.entityShadows().set(false);

            opts.mipmapLevels().set(OptConfig.MIPMAP_LEVELS.get());

            opts.entityDistanceScaling().set(0.5);

            opts.graphicsMode().set(GraphicsStatus.FAST);

            opts.save();

            AndroidOptMod.LOGGER.info("[AndroidOpt] ✓ RenderOptimizer appliqué (options sauvegardées).");
        });
    }

    private RenderOptimizer() {}
}
