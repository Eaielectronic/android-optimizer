package fr.eaielectronic.androidopt.client.ui;

import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;

public final class ConfigScreen extends Screen {
    private static final int HEADER = 24, TABS = 22, FOOTER = 40, GAP = 3;

    private final Screen parent;
    private final List<Pages.Tab> tabs = Pages.tabs();
    private int tab;
    private int left, colWidth, contentHeight;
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
        colWidth = Math.min(width - 24, 460);
        left = (width - colWidth) / 2;
        selectTab(tab);
    }

    private void selectTab(int index) {
        tab = index;
        scroll = 0;
        contentHeight = rows().stream().mapToInt(r -> r.height() + GAP).sum();
    }

    private List<Row> rows() {
        return tabs.get(tab).rows();
    }

    private int viewTop() {
        return HEADER + TABS;
    }

    private double maxScroll() {
        return Math.max(0, contentHeight - (height - viewTop() - FOOTER) + 4);
    }

    private int rowTop(int index) {
        int y = viewTop() + 4 - (int) scroll;
        for (int i = 0; i < index; i++) y += rows().get(i).height() + GAP;
        return y;
    }

    private int rowAt(double my) {
        for (int i = 0; i < rows().size(); i++) {
            int top = rowTop(i);
            if (my >= top && my < top + rows().get(i).height()) return i;
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, Painter.BG);
        g.drawCenteredString(font, title, width / 2, 8, Painter.TEXT);
        drawTabs(g);

        Painter painter = new Painter(g, font, left, colWidth);
        g.enableScissor(0, viewTop(), width, height - FOOTER);
        for (int i = 0; i < rows().size(); i++) {
            int top = rowTop(i);
            if (top + rows().get(i).height() >= viewTop() && top <= height - FOOTER) painter.row(rows().get(i), top);
        }
        g.disableScissor();

        drawScrollbar(g);
        g.fill(0, height - FOOTER, width, height, Painter.BG);
        g.fill(left, height - FOOTER + 6, left + colWidth, height - FOOTER + 34, Painter.ACCENT);
        g.drawCenteredString(font, I18n.get("androidopt.ui.done"), width / 2, height - FOOTER + 16, Painter.TEXT);
    }

    private void drawTabs(GuiGraphics g) {
        int each = colWidth / tabs.size();
        for (int i = 0; i < tabs.size(); i++) {
            int x = left + i * each;
            g.fill(x + 1, HEADER, x + each - 1, HEADER + TABS - 3, i == tab ? Painter.ACCENT : Painter.CARD);
            g.drawCenteredString(font, font.plainSubstrByWidth(I18n.get("androidopt.tab." + tabs.get(i).key()), each - 4),
                x + each / 2, HEADER + 5, Painter.TEXT);
        }
    }

    private void drawScrollbar(GuiGraphics g) {
        double max = maxScroll();
        if (max <= 0) return;
        int view = height - viewTop() - FOOTER;
        int thumb = Math.max(20, (int) (view * (double) view / contentHeight));
        int y = viewTop() + (int) ((view - thumb) * scroll / max);
        g.fill(left + colWidth + 3, y, left + colWidth + 6, y + thumb, Painter.TRACK);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (my >= height - FOOTER) {
            onClose();
        } else if (my >= HEADER && my < viewTop()) {
            int index = (int) ((mx - left) / (colWidth / tabs.size()));
            if (index >= 0 && index < tabs.size()) selectTab(index);
        } else {
            pressedY = my;
            moved = false;
            int i = my >= viewTop() ? rowAt(my) : -1;
            pressed = i < 0 ? null : rows().get(i);
            if (isScrubber(pressed) && my >= rowTop(i) + 14) {
                scrub(pressed, mx);
            } else if (isScrubber(pressed)) {
                pressed = null;
            }
        }
        return true;
    }

    private static boolean isScrubber(Row row) {
        return row instanceof Row.Slider || row instanceof Row.Choice;
    }

    private void scrub(Row row, double mx) {
        double ratio = Mth.clamp((mx - left - Painter.PAD) / (colWidth - 2 * Painter.PAD), 0, 1);
        if (row instanceof Row.Slider s) {
            s.cfg().set(s.min() + (int) Math.round(ratio * (s.max() - s.min())));
        } else if (row instanceof Row.Choice c) {
            c.cfg().set(c.ids().get((int) Math.round(ratio * (c.ids().size() - 1))));
        }
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (isScrubber(pressed)) {
            scrub(pressed, mx);
        } else {
            if (Math.abs(my - pressedY) > 6) moved = true;
            scroll = Mth.clamp(scroll - dy, 0, maxScroll());
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (pressed instanceof Row.Toggle t && !moved) t.cfg().set(!t.cfg().get());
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
