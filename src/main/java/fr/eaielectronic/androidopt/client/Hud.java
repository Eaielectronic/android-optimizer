package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import fr.eaielectronic.androidopt.device.Device;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class Hud {
    private static final int REFRESH_FRAMES = 10;

    private static String line = "";
    private static int frame;

    private Hud() {}

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        if (!Config.active() || !Config.SHOW_HUD.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getDebugOverlay().showDebugScreen()) return;
        if (frame++ % REFRESH_FRAMES == 0) line = build(mc);
        if (line.isEmpty()) return;

        GuiGraphics g = event.getGuiGraphics();
        g.fill(2, 2, mc.font.width(line) + 8, 14, 0x90000000);
        g.drawString(mc.font, line, 5, 4, 0xFFFFFF);
    }

    private static String build(Minecraft mc) {
        StringBuilder sb = new StringBuilder();
        if (Config.HUD_FPS.get()) sb.append("§7FPS §f").append(mc.getFps()).append(' ');
        if (Config.HUD_RAM.get()) sb.append("§7RAM §f").append(MemoryGuard.usagePercent()).append("% ");
        if (Config.HUD_HEAT.get() && Thermal.celsius() >= 0) sb.append("§7").append(Thermal.celsius()).append("°C ");
        if (Config.HUD_LOAD.get()) sb.append(FrameBudget.level().color).append(FrameBudget.level().name()).append(' ');
        if (Config.HUD_FREEZE.get()) {
            sb.append("§7Freeze §f").append(FreezeMonitor.count()).append('/').append(FreezeMonitor.worstMs()).append("ms ");
        }
        if (Config.HUD_CHIP.get()) sb.append("§7").append(Device.chip().name());
        return sb.toString().trim();
    }
}
