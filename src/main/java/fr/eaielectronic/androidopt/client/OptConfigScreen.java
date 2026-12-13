package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.OptConfig;
import fr.eaielectronic.androidopt.SocDetector;
import fr.eaielectronic.androidopt.SocProfile;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class OptConfigScreen extends Screen {
    private final Screen parent;
    private final ConfigPages pages = new ConfigPages(this);
    private Page currentPage = Page.HOME;

    private final List<LabelEntry> pendingLabels = new ArrayList<>();
    private record LabelEntry(int cx, int y, String text) {}

    private final java.util.Map<ModConfigSpec.ConfigValue<?>, Object> pendingConfig = new java.util.HashMap<>();

    @SuppressWarnings("unchecked")
    <T> T getPending(ModConfigSpec.ConfigValue<T> cfg) {
        if (pendingConfig.containsKey(cfg)) {
            return (T) pendingConfig.get(cfg);
        }
        return cfg.get();
    }

    private <T> void setPending(ModConfigSpec.ConfigValue<T> cfg, T value) {
        pendingConfig.put(cfg, value);
    }

    static final int BTN_W = 204;
    static final int BTN_H = 20;
    static final int GAP   = 24;

    public OptConfigScreen(Screen parent) {
        super(Component.literal("Android Optimizer"));
        this.parent = parent;
    }

    enum Page {
        HOME, RENDER, MEMORY, CREATE, SOUND, WORLD, SOC, DIAG, THERMAL, DOC
    }

    @Override
    protected void init() {
        clearWidgets();
        pendingLabels.clear();

        switch (currentPage) {
            case HOME   -> buildHome();
            case RENDER -> pages.buildRender();
            case MEMORY -> pages.buildMemory();
            case CREATE -> pages.buildCreate();
            case SOUND  -> pages.buildSound();
            case WORLD  -> pages.buildWorld();
            case SOC    -> pages.buildSoc();
            case DIAG   -> pages.buildDiag();
            case THERMAL-> pages.buildThermal();
            case DOC    -> pages.buildDoc();
        }

        if (currentPage != Page.HOME) {
            addBtn(this.width / 2 - 75, this.height - 28, 150, BTN_H,
                tr("androidopt.ui.back"), b -> { currentPage = Page.HOME; init(); });
        } else {
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE,
                b -> { saveAndClose(); })
                .bounds(this.width / 2 - 75, this.height - 28, 150, BTN_H).build());
        }
    }

    @SuppressWarnings("unchecked")
    private void saveAndClose() {
        boolean changed = !pendingConfig.isEmpty();
        for (java.util.Map.Entry<ModConfigSpec.ConfigValue<?>, Object> entry : pendingConfig.entrySet()) {
            ((ModConfigSpec.ConfigValue<Object>) entry.getKey()).set(entry.getValue());
        }
        pendingConfig.clear();

        if (changed) {
            java.util.concurrent.CompletableFuture.runAsync(() -> {
                try {
                    OptConfig.SPEC.save();
                    fr.eaielectronic.androidopt.AndroidOptMod.LOGGER.info("[OptConfig] Configuration saved async");
                } catch (Exception e) {
                    fr.eaielectronic.androidopt.AndroidOptMod.LOGGER.error("[OptConfig] Failed to save config", e);
                }
            });
        }
        minecraft.setScreen(parent);
    }

    private void buildHome() {
        addBtn(this.width - 110, 8, 100, 20, tr("androidopt.ui.docs"), b -> { currentPage = Page.DOC; init(); });

        int cx = this.width / 2;
        int y  = 34;
        int bw = 180;
        int bh = 20;
        int gap = 24;

        addToggle("androidopt.config.force_pc", OptConfig.FORCE_ENABLE, cx - bw / 2, y, bw, bh);
        y += gap;

        int pw = bw * 2 + 8;
        addBtn(cx - pw / 2, y, pw, bh, tr("androidopt.ui.max_fps"), b -> {
            setPending(OptConfig.MEMORY_WATCHDOG, false);
            setPending(OptConfig.TEXTURE_CACHE_EVICTOR, false);
            setPending(OptConfig.SECTION_BUFFER_LIMIT, false);
            setPending(OptConfig.PONDER_CACHE_CLEAR, false);
            setPending(OptConfig.FLYWHEEL_BUFFER_CULLER, false);
            setPending(OptConfig.BER_CULL_DISTANCE, 8);
            setPending(OptConfig.FLUID_CULL_DISTANCE, 6);
            setPending(OptConfig.GOGGLE_CULL_DISTANCE, 4);
            setPending(OptConfig.ENTITY_THROTTLE_DISTANCE, 16);
            setPending(OptConfig.TICK_SKIP_DISTANCE, 12);
            setPending(OptConfig.RENDER_DISTANCE, 4);
            setPending(OptConfig.CHUNK_REBUILDS_PER_FRAME, 1);
            b.setMessage(Component.literal(tr("androidopt.ui.max_fps_done")));
            init();
        });
        y += gap;

        addBtn(cx - pw / 2, y, pw, bh, tr("androidopt.ui.enable_all"), b -> {
            setPending(OptConfig.RENDER_OPTS, true);
            setPending(OptConfig.DISABLE_CLOUDS, true);
            setPending(OptConfig.DISABLE_AMBIENT_OCCLUSION, true);
            setPending(OptConfig.DISABLE_ENTITY_SHADOWS, true);
            setPending(OptConfig.MINIMAL_PARTICLES, true);
            setPending(OptConfig.CREATE_PARTICLES_FILTER, true);
            setPending(OptConfig.MEMORY_WATCHDOG, true);
            setPending(OptConfig.TEXTURE_CACHE_EVICTOR, true);
            setPending(OptConfig.SECTION_BUFFER_LIMIT, true);
            setPending(OptConfig.PONDER_CACHE_CLEAR, true);
            setPending(OptConfig.CREATE_BER_CULLER, true);
            setPending(OptConfig.CHUNK_REBUILD_THROTTLER, true);
            setPending(OptConfig.FLYWHEEL_BUFFER_CULLER, true);
            setPending(OptConfig.FLYWHEEL_BACKEND_FORCE, true);
            setPending(OptConfig.FLUID_RENDER_CULLER, true);
            setPending(OptConfig.STOPPED_CONTRAPTION_SKIP, true);
            setPending(OptConfig.ENTITY_THROTTLER, true);
            setPending(OptConfig.TICK_SKIPPER, true);
            setPending(OptConfig.AMBIENT_SOUND_SUPPRESSOR, true);
            setPending(OptConfig.WEATHER_SUPPRESSOR, true);
            setPending(OptConfig.CHUNK_UNLOADER, true);
            setPending(OptConfig.ASYNC_WORLD_SAVE, true);
            setPending(OptConfig.BER_CULL_DISTANCE, 16);
            setPending(OptConfig.FLUID_CULL_DISTANCE, 12);
            setPending(OptConfig.GOGGLE_CULL_DISTANCE, 8);
            setPending(OptConfig.ENTITY_THROTTLE_DISTANCE, 32);
            setPending(OptConfig.TICK_SKIP_DISTANCE, 24);
            setPending(OptConfig.RENDER_DISTANCE, 6);
            setPending(OptConfig.CHUNK_REBUILDS_PER_FRAME, 1);
            setPending(OptConfig.TEXTURE_DOWNSCALE_ENABLED, true);
            setPending(OptConfig.CONTRAPTION_MEMORY_CLEANUP, true);
            setPending(OptConfig.SABLE_UDP_FIX, true);
            b.setMessage(Component.literal(tr("androidopt.ui.enable_all_done")));
            init();
        });
        y += gap + 4;

        int lx = cx - bw - 4;
        int rx = cx + 4;

        addPageBtn("androidopt.page.render",    Page.RENDER, lx, y, bw, bh);
        addPageBtn("androidopt.page.memory",  Page.MEMORY, rx, y, bw, bh);
        y += gap;
        Button createBtn = addPageBtn("androidopt.page.create", Page.CREATE, lx, y, bw, bh);
        if (!net.neoforged.fml.ModList.get().isLoaded("create")) {
            createBtn.active = false;
            createBtn.setMessage(Component.literal(tr("androidopt.ui.create_missing")));
        }
        addPageBtn("androidopt.page.sound",            Page.SOUND,  rx, y, bw, bh);
        y += gap;
        addPageBtn("androidopt.page.world",Page.WORLD,  lx, y, bw, bh);
        addPageBtn("androidopt.page.soc",     Page.SOC,    rx, y, bw, bh);
        y += gap;
        addPageBtn("androidopt.page.diag",     Page.DIAG,   lx, y, bw, bh);
        addPageBtn("androidopt.page.thermal",  Page.THERMAL,rx, y, bw, bh);
        y += gap + 2;

        String state = OptConfig.isActive() ? tr("androidopt.ui.active") : tr("androidopt.ui.inactive");
        label(cx, y, state);
        SocProfile soc = SocDetector.DETECTED_PROFILE;
        String socColor = SocDetector.detectionSucceeded ? "§a" : "§e";
        label(cx, y + 10, tr("androidopt.ui.soc", socColor + soc.name));
    }

    void row(int lx, int rx, int y,
                     String lLabel, ModConfigSpec.BooleanValue lCfg,
                     String rLabel, ModConfigSpec.BooleanValue rCfg) {
        addToggle(lLabel, lCfg, lx, y, BTN_W, BTN_H);
        addToggle(rLabel, rCfg, rx, y, BTN_W, BTN_H);
    }

    void addToggle(String label, ModConfigSpec.BooleanValue cfg, int x, int y, int w, int h) {
        addRenderableWidget(Button.builder(
            buildLabel(label, getPending(cfg)),
            b -> { boolean v = !getPending(cfg); setPending(cfg, v); b.setMessage(buildLabel(label, v)); }
        ).bounds(x, y, w, h).tooltip(tip(label)).build());
    }

    private Button addPageBtn(String key, Page page, int x, int y, int w, int h) {
        return addRenderableWidget(Button.builder(
            Component.literal("§e" + I18n.get(key)),
            b -> { currentPage = page; init(); }
        ).bounds(x, y, w, h).build());
    }

    void addBtn(int x, int y, int w, int h, String label, Button.OnPress action) {
        addRenderableWidget(Button.builder(Component.literal(label), action)
            .bounds(x, y, w, h).build());
    }

    void addIntSlider(String key, ModConfigSpec.IntValue cfg,
                               int min, int max, int x, int y, int w, int h) {
        var slider = new net.minecraft.client.gui.components.AbstractSliderButton(
                x, y, w, h, Component.empty(), 0.0) {
            private int pendingValue = getPending(cfg);

            {
                this.value = (double) (pendingValue - min) / (max - min);
                this.updateMessage();
            }
            @Override
            protected void updateMessage() {
                pendingValue = min + (int) Math.round(this.value * (max - min));
                setMessage(Component.literal("§f" + I18n.get(key) + " : §e" + pendingValue));
            }
            @Override
            protected void applyValue() {
                pendingValue = min + (int) Math.round(this.value * (max - min));
                setPending(cfg, pendingValue);
            }

            @Override
            public void onRelease(double mouseX, double mouseY) {
                super.onRelease(mouseX, mouseY);
                setPending(cfg, pendingValue);
            }
        };
        slider.setTooltip(tip(key));
        addRenderableWidget(slider);
    }

    void label(int cx, int y, String text) {
        pendingLabels.add(new LabelEntry(cx, y, text));
    }

    static String tr(String key, Object... args) {
        return I18n.get(key, args);
    }

    private static net.minecraft.client.gui.components.Tooltip tip(String key) {
        String k = key + ".tooltip";
        return I18n.exists(k) ? net.minecraft.client.gui.components.Tooltip.create(Component.translatable(k)) : null;
    }

    private static Component buildLabel(String key, boolean value) {
        return Component.literal((value ? "§a[ON]  " : "§c[OFF] ") + "§f" + I18n.get(key));
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        renderBackground(gfx, mouseX, mouseY, delta);

        gfx.drawCenteredString(font, title, width / 2, 8, 0xFFFFAA00);

        String[] pageTitles = {"", I18n.get("androidopt.page.render"), I18n.get("androidopt.page.memory"),
            I18n.get("androidopt.page.create"), I18n.get("androidopt.page.sound"), I18n.get("androidopt.page.world"),
            I18n.get("androidopt.page.soc"), I18n.get("androidopt.page.diag"), I18n.get("androidopt.page.thermal"), I18n.get("androidopt.ui.documentation")};
        String sub = currentPage == Page.HOME
            ? (OptConfig.isActive() ? tr("androidopt.ui.active_short") : tr("androidopt.ui.inactive_short"))
            : "§e── " + pageTitles[currentPage.ordinal()] + " ──";
        gfx.drawCenteredString(font, Component.literal(sub), width / 2, 20, 0xFFFFFFFF);

        super.render(gfx, mouseX, mouseY, delta);

        for (LabelEntry e : pendingLabels) {
            gfx.drawCenteredString(font, Component.literal(e.text()), e.cx(), e.y(), 0xFFAAAAAA);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
