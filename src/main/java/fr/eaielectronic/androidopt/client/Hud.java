package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.Config;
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

        GuiGraphics g = event.getGuiGraphics();
        g.fill(2, 2, mc.font.width(line) + 8, 14, 0x90000000);
        g.drawString(mc.font, line, 5, 4, 0xFFFFFF);
    }

    private static String build(Minecraft mc) {
        FrameBudget.Level level = FrameBudget.level();
        StringBuilder sb = new StringBuilder("§7FPS §f").append(mc.getFps())
            .append(" §7RAM §f").append(MemoryGuard.usagePercent()).append('%');
        if (Thermal.celsius() >= 0) sb.append(" §7").append(Thermal.celsius()).append("°C");
        return sb.append(' ').append(level.color).append(level.name()).toString();
    }
}
