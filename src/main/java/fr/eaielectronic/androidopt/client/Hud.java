package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import fr.eaielectronic.androidopt.device.Device;
import java.util.List;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class Hud {
    private static final int REFRESH_FRAMES = 10;
    private static final int MARGIN = 2;

    private static String line = "";
    private static int frame;

    private Hud() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRender(RenderGuiEvent.Post event) {
        if (!Config.active() || !Config.SHOW_HUD.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getDebugOverlay().showDebugScreen() || mc.options.hideGui) return;
        if (frame++ % REFRESH_FRAMES == 0) line = build(mc);
        if (line.isEmpty()) return;

        GuiGraphics g = event.getGuiGraphics();
        boolean discreet = Config.HUD_DISCREET.get();
        float scale = discreet ? 0.7f : 1f;
        int w = mc.font.width(line) + 6;
        int h = 12;
        String corner = Config.HUD_CORNER.get();
        int off = Config.HUD_OFFSET.get();
        float sw = w * scale, sh = h * scale;
        float x = corner.endsWith("right") ? g.guiWidth() - sw - MARGIN : MARGIN;
        float y = corner.startsWith("bottom") ? g.guiHeight() - sh - MARGIN - off : MARGIN + off;
        g.pose().pushPose();
        g.pose().translate(x, y, 1000);
        g.pose().scale(scale, scale, 1f);
        if (!discreet) g.fill(0, 0, w, h, 0x90000000);
        g.drawString(mc.font, line, 3, 2, discreet ? 0xB0FFFFFF : 0xFFFFFFFF, discreet);
        g.pose().popPose();
    }

    public static final KeyMapping TOGGLE = new KeyMapping("androidopt.key.hud", GLFW.GLFW_KEY_F7, "androidopt.key.category");

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        while (TOGGLE.consumeClick()) {
            if (!Config.SPEC.isLoaded()) continue;
            Config.SHOW_HUD.set(!Config.SHOW_HUD.get());
            Config.SPEC.save();
        }
    }

    @SubscribeEvent
    public static void onDebug(CustomizeGuiOverlayEvent.DebugText event) {
        if (!Config.active()) return;
        List<String> right = event.getRight();
        List<String> ours = new java.util.ArrayList<>();
        ours.add("");
        ours.add("§6[Android Optimizer]");
        ours.add("RAM " + MemoryGuard.usagePercent() + "% (" + Config.RAM_BUDGET.get() + " MB budget)");
        if (Thermal.celsius() >= 0) ours.add("Heat " + Thermal.celsius() + "°C");
        ours.add("Load " + FrameBudget.level().color + FrameBudget.level().name());
        ours.add("Freezes/60s " + FreezeMonitor.count() + ", worst " + FreezeMonitor.worstMs() + " ms");
        ours.add("Chip " + Device.chip().name());
        right.addAll(insertAt(right), ours);
    }

    private static int insertAt(List<String> right) {
        for (int i = 0; i < right.size(); i++) {
            if (right.get(i) != null && right.get(i).startsWith("Allocated")) return i + 1;
        }
        return Math.min(4, right.size());
    }

    private static String build(Minecraft mc) {
        StringBuilder sb = new StringBuilder();
        if (Config.HUD_FPS.get()) sb.append("§7FPS §f").append(mc.getFps()).append(' ');
        if (Config.HUD_FRAME.get()) sb.append("§f").append(FrameBudget.averageMs()).append("§7ms ");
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
