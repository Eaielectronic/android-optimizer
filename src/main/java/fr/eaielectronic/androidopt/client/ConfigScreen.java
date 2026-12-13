package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

public final class ConfigScreen extends Screen {
    private static final int HEADER = 28, FOOTER = 40, ROW = 34, SECTION = 22, GAP = 3, PAD = 12;
    private static final int BG = 0xF0101418, CARD = 0xFF1B222B, TRACK = 0xFF3A4450, ACCENT = 0xFF2FBF71;
    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8D99A6;

    private sealed interface Row permits Section, Toggle, Slider {
        String key();

        default int height() {
            return this instanceof Section ? SECTION : ROW;
        }
    }

    private record Section(String key) implements Row {}

    private record Toggle(String key, ModConfigSpec.BooleanValue cfg) implements Row {}

    private record Slider(String key, ModConfigSpec.IntValue cfg, int min, int max, boolean zeroIsAuto) implements Row {}

    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private int[] tops = new int[0];
    private int contentHeight;
    private int left, colWidth;
    private double scroll;
    private Row pressed;
    private double pressedY;
    private boolean moved;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Android Optimizer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        colWidth = Math.min(width - 24, 440);
        left = (width - colWidth) / 2;
        rows.clear();
        rows.add(new Section("androidopt.section.display"));
        rows.add(new Slider("androidopt.opt.render_distance", Config.RENDER_DISTANCE, 0, 32, true));
        rows.add(new Toggle("androidopt.opt.clouds_off", Config.CLOUDS_OFF));
        rows.add(new Toggle("androidopt.opt.shadows_off", Config.SHADOWS_OFF));
        rows.add(new Toggle("androidopt.opt.smooth_light_off", Config.SMOOTH_LIGHT_OFF));
        rows.add(new Toggle("androidopt.opt.minimal_particles", Config.MINIMAL_PARTICLES));
        rows.add(new Slider("androidopt.opt.mipmaps", Config.MIPMAPS, 0, 4, false));
        rows.add(new Toggle("androidopt.opt.halve_textures", Config.HALVE_TEXTURES));
        rows.add(new Toggle("androidopt.opt.weather_off", Config.WEATHER_OFF));
        rows.add(new Section("androidopt.section.performance"));
        rows.add(new Slider("androidopt.opt.ber_range", Config.BER_RANGE, 16, 128, false));
        rows.add(new Toggle("androidopt.opt.show_hud", Config.SHOW_HUD));
        rows.add(new Section("androidopt.section.memory"));
        rows.add(new Slider("androidopt.opt.gc_soft", Config.GC_SOFT, 50, 95, false));
        rows.add(new Slider("androidopt.opt.gc_critical", Config.GC_CRITICAL, 70, 99, false));
        rows.add(new Section("androidopt.section.thermal"));
        rows.add(new Slider("androidopt.opt.heat_warn", Config.HEAT_WARN, 35, 80, false));
        rows.add(new Slider("androidopt.opt.heat_critical", Config.HEAT_CRITICAL, 40, 90, false));
        rows.add(new Section("androidopt.section.misc"));
        rows.add(new Toggle("androidopt.opt.update_check", Config.UPDATE_CHECK));
        rows.add(new Toggle("androidopt.opt.force_desktop", Config.FORCE_DESKTOP));
        layout();
    }

    private void layout() {
        tops = new int[rows.size()];
        int y = 0;
        for (int i = 0; i < rows.size(); i++) {
            tops[i] = y;
            y += rows.get(i).height() + GAP;
        }
        contentHeight = y;
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private double maxScroll() {
        return Math.max(0, contentHeight - (height - HEADER - FOOTER));
    }

    private int rowTop(int i) {
        return HEADER + 6 + tops[i] - (int) scroll;
    }

    private int rowAt(double my) {
        for (int i = 0; i < rows.size(); i++) {
            int top = rowTop(i);
            if (my >= top && my < top + rows.get(i).height()) return i;
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, BG);
        g.drawCenteredString(font, title, width / 2, 10, TEXT);
        g.fill(left, HEADER - 2, left + colWidth, HEADER - 1, ACCENT);

        g.enableScissor(0, HEADER, width, height - FOOTER);
        for (int i = 0; i < rows.size(); i++) {
            int top = rowTop(i);
            if (top + rows.get(i).height() < HEADER || top > height - FOOTER) continue;
            drawRow(g, rows.get(i), top);
        }
        g.disableScissor();

        drawScrollbar(g);
        drawDoneButton(g);
    }

    private void drawRow(GuiGraphics g, Row row, int top) {
        if (row instanceof Section) {
            g.drawString(font, I18n.get(row.key()).toUpperCase(), left + 4, top + 10, ACCENT);
            return;
        }
        g.fill(left, top, left + colWidth, top + ROW, CARD);
        g.drawString(font, font.plainSubstrByWidth(I18n.get(row.key()), colWidth - 90), left + PAD, top + 5, TEXT);
        String desc = row.key() + ".desc";
        if (row instanceof Toggle t) {
            drawDescription(g, desc, top + 18, colWidth - 76);
            drawSwitch(g, t.cfg().get(), left + colWidth - PAD - 40, top + ROW / 2 - 10);
        } else if (row instanceof Slider s) {
            drawSlider(g, s, top);
        }
    }

    private void drawDescription(GuiGraphics g, String key, int y, int maxWidth) {
        if (I18n.exists(key)) g.drawString(font, font.plainSubstrByWidth(I18n.get(key), maxWidth), left + PAD, y, MUTED);
    }

    private void drawSwitch(GuiGraphics g, boolean on, int x, int y) {
        g.fill(x, y, x + 40, y + 20, on ? ACCENT : TRACK);
        g.fill(on ? x + 22 : x + 2, y + 2, on ? x + 38 : x + 18, y + 18, TEXT);
    }

    private void drawSlider(GuiGraphics g, Slider s, int top) {
        int value = s.cfg().get();
        String shown = value == 0 && s.zeroIsAuto() ? I18n.get("androidopt.ui.auto") : String.valueOf(value);
        g.drawString(font, shown, left + colWidth - PAD - font.width(shown), top + 5, ACCENT);
        int x0 = left + PAD, x1 = left + colWidth - PAD, y = top + ROW - 9;
        int knob = x0 + (x1 - x0) * (value - s.min()) / (s.max() - s.min());
        g.fill(x0, y, x1, y + 4, TRACK);
        g.fill(x0, y, knob, y + 4, ACCENT);
        g.fill(knob - 4, y - 5, knob + 4, y + 9, TEXT);
    }

    private void drawScrollbar(GuiGraphics g) {
        double max = maxScroll();
        if (max <= 0) return;
        int view = height - HEADER - FOOTER;
        int thumb = Math.max(20, (int) (view * (double) view / contentHeight));
        int y = HEADER + (int) ((view - thumb) * scroll / max);
        g.fill(left + colWidth + 3, y, left + colWidth + 6, y + thumb, TRACK);
    }

    private void drawDoneButton(GuiGraphics g) {
        g.fill(0, height - FOOTER, width, height, BG);
        int y = height - FOOTER + 6;
        g.fill(left, y, left + colWidth, y + 28, ACCENT);
        g.drawCenteredString(font, I18n.get("androidopt.ui.done"), width / 2, y + 10, TEXT);
    }

    private void setSlider(Slider s, double mx) {
        double ratio = Mth.clamp((mx - left - PAD) / (colWidth - 2 * PAD), 0, 1);
        s.cfg().set(s.min() + (int) Math.round(ratio * (s.max() - s.min())));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (my >= height - FOOTER) {
            onClose();
            return true;
        }
        pressedY = my;
        moved = false;
        int i = my >= HEADER ? rowAt(my) : -1;
        pressed = i < 0 ? null : rows.get(i);
        if (pressed instanceof Slider s && my >= rowTop(i) + 14) {
            setSlider(s, mx);
        } else if (pressed instanceof Slider) {
            pressed = null;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (pressed instanceof Slider s) {
            setSlider(s, mx);
        } else {
            if (Math.abs(my - pressedY) > 6) moved = true;
            scroll = Mth.clamp(scroll - dy, 0, maxScroll());
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (pressed instanceof Toggle t && !moved) t.cfg().set(!t.cfg().get());
        pressed = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - scrollY * 30, 0, maxScroll());
        return true;
    }

    @Override
    public void onClose() {
        Config.SPEC.save();
        minecraft.setScreen(parent);
    }
}
