package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.client.ui.ConfigScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ClientInit {
    private ClientInit() {}

    public static void register(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
        bus.addListener((FMLClientSetupEvent e) -> JeiTweak.apply());
        bus.addListener(AthenaTrim::onBaked);
        bus.addListener(Hud::registerKeys);
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            RenderTweaks.apply();
            ThreadAffinity.pinCurrentThread();
            UpdateChecker.start();
        }));
    }
}
