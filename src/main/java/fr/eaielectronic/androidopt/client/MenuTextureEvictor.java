package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class MenuTextureEvictor {
    private static final String PANORAMA = "textures/gui/title/background/panorama_";

    private MenuTextureEvictor() {}

    @SubscribeEvent
    public static void onJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (!Config.active() || !Config.MENU_EVICT.get()) return;
        var textures = Minecraft.getInstance().getTextureManager();
        for (int face = 0; face < 6; face++) {
            textures.release(ResourceLocation.withDefaultNamespace(PANORAMA + face + ".png"));
        }
        textures.release(ResourceLocation.withDefaultNamespace(PANORAMA + "overlay.png"));
    }
}
