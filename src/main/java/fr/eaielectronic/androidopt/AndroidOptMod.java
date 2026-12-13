package fr.eaielectronic.androidopt;

import com.mojang.logging.LogUtils;
import fr.eaielectronic.androidopt.client.ClientInit;
import fr.eaielectronic.androidopt.config.Config;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(AndroidOptMod.MODID)
public final class AndroidOptMod {
    public static final String MODID = "androidopt";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AndroidOptMod(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) ClientInit.register(bus, container);
    }
}
