package fr.eaielectronic.androidopt.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;

final class Painter {
    static final int PAD = 12;
    static final int BG = 0xF0101418, CARD = 0xFF1B222B, TRACK = 0xFF3A4450, ACCENT = 0xFF2FBF71;
    static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8D99A6;

    private final GuiGraphics g;
    private final Font font;
    private final int left, width;

    Painter(GuiGraphics g, Font font, int left, int width) {
        this.g = g;
        this.font = font;
        this.left = left;
        this.width = width;
    }

    void row(Row row, int top) {
        if (row instanceof Row.Section) {
            g.drawString(font, I18n.get(row.key()).toUpperCase(), left + 4, top + 10, ACCENT);
            return;
        }
        g.fill(left, top, left + width, top + row.height(), CARD);
        g.drawString(font, font.plainSubstrByWidth(I18n.get(row.key()), width - 90), left + PAD, top + 5, TEXT);
        switch (row) {
            case Row.Toggle t -> toggle(t, top);
            case Row.Slider s -> slider(top, s.cfg().get(), s.min(), s.max(), s.zeroIsAuto() && s.cfg().get() == 0
                ? I18n.get("androidopt.ui.auto") : String.valueOf(s.cfg().get()));
            case Row.Choice c -> choice(c, top);
            case Row.Info i -> value(i.text().get(), top, ACCENT);
            case Row.Section s -> { }
        }
    }

    private void toggle(Row.Toggle t, int top) {
        String desc = t.key() + ".desc";
        if (I18n.exists(desc)) g.drawString(font, font.plainSubstrByWidth(I18n.get(desc), width - 76), left + PAD, top + 18, MUTED);
        boolean on = t.cfg().get();
        int x = left + width - PAD - 40, y = top + 7;
        g.fill(x, y, x + 40, y + 20, on ? ACCENT : TRACK);
        g.fill(on ? x + 22 : x + 2, y + 2, on ? x + 38 : x + 18, y + 18, TEXT);
    }

    private void choice(Row.Choice c, int top) {
        int index = Math.max(0, c.ids().indexOf(c.cfg().get()));
        String name = c.cfg().get().isEmpty() ? I18n.get("androidopt.ui.auto") : c.label().apply(c.cfg().get());
        slider(top, index, 0, c.ids().size() - 1, name);
    }

    private void slider(int top, int value, int min, int max, String shown) {
        value(shown, top, ACCENT);
        int x0 = left + PAD, x1 = left + width - PAD, y = top + 25;
        int knob = x0 + (x1 - x0) * (value - min) / Math.max(1, max - min);
        g.fill(x0, y, x1, y + 4, TRACK);
        g.fill(x0, y, knob, y + 4, ACCENT);
        g.fill(knob - 4, y - 5, knob + 4, y + 9, TEXT);
    }

    private void value(String text, int top, int color) {
        g.drawString(font, text, left + width - PAD - font.width(text), top + 5, color);
    }
}
