package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.Config;
import fr.eaielectronic.androidopt.Device;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;

final class RenderTweaks {
    private RenderTweaks() {}

    static void apply() {
        if (!Config.active()) return;
        Options options = Minecraft.getInstance().options;
        int distance = Config.RENDER_DISTANCE.get();
        if (distance == 0) distance = Device.soc().renderDistance();

        cap(options.renderDistance(), distance);
        cap(options.simulationDistance(), distance + 1);
        options.biomeBlendRadius().set(0);
        options.entityDistanceScaling().set(0.5);
        options.graphicsMode().set(GraphicsStatus.FAST);
        options.mipmapLevels().set(Config.MIPMAPS.get());

        if (Config.CLOUDS_OFF.get()) options.cloudStatus().set(CloudStatus.OFF);
        if (Config.SHADOWS_OFF.get()) options.entityShadows().set(false);
        if (Config.SMOOTH_LIGHT_OFF.get()) options.ambientOcclusion().set(false);
        if (Config.MINIMAL_PARTICLES.get()) options.particles().set(ParticleStatus.MINIMAL);
        options.save();
    }

    private static void cap(net.minecraft.client.OptionInstance<Integer> option, int max) {
        if (option.get() > max) option.set(max);
    }
}
