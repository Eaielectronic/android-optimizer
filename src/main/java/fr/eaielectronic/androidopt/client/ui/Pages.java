package fr.eaielectronic.androidopt.client.ui;

import fr.eaielectronic.androidopt.config.Config;
import fr.eaielectronic.androidopt.device.Chip;
import fr.eaielectronic.androidopt.device.Device;

import java.util.ArrayList;
import java.util.List;

final class Pages {
    record Tab(String key, List<Row> rows) {}

    private Pages() {}

    static List<Tab> tabs() {
        return List.of(display(), speed(), memory(), create(), chip(), hud(), more());
    }

    private static Tab display() {
        return new Tab("display", List.of(
            toggle("render_tweaks", Config.RENDER_TWEAKS),
            slider("render_distance", Config.RENDER_DISTANCE, 0, 32, true),
            slider("entity_distance", Config.ENTITY_DISTANCE, 50, 200),
            toggle("clouds_off", Config.CLOUDS_OFF),
            toggle("shadows_off", Config.SHADOWS_OFF),
            toggle("smooth_light_off", Config.SMOOTH_LIGHT_OFF),
            toggle("minimal_particles", Config.MINIMAL_PARTICLES),
            slider("mipmaps", Config.MIPMAPS, 0, 4),
            toggle("halve_textures", Config.HALVE_TEXTURES),
            toggle("weather_off", Config.WEATHER_OFF)));
    }

    private static Tab speed() {
        return new Tab("speed", List.of(
            new Row.Section("androidopt.section.draw"),
            toggle("ber_cull", Config.BER_CULL),
            slider("ber_range", Config.BER_RANGE, 16, 128),
            toggle("upload_throttle", Config.UPLOAD_THROTTLE),
            slider("uploads_per_frame", Config.UPLOADS_PER_FRAME, 1, 16),
            slider("animation_blend", Config.ANIMATION_BLEND, 0, 8),
            slider("ambient_ticks", Config.AMBIENT_TICKS, 1, 4),
            new Row.Section("androidopt.section.heat"),
            toggle("thermal", Config.THERMAL),
            slider("heat_warn", Config.HEAT_WARN, 35, 80),
            slider("heat_critical", Config.HEAT_CRITICAL, 40, 90)));
    }

    private static Tab memory() {
        return new Tab("memory", List.of(
            toggle("watchdog", Config.WATCHDOG),
            toggle("force_gc", Config.FORCE_GC),
            slider("gc_soft", Config.GC_SOFT, 50, 95),
            slider("gc_critical", Config.GC_CRITICAL, 70, 99),
            slider("gc_interval", Config.GC_INTERVAL, 20, 1200),
            slider("ram_budget", Config.RAM_BUDGET, 1500, 8192),
            toggle("buffer_limit", Config.BUFFER_LIMIT),
            slider("section_buffers", Config.SECTION_BUFFERS, 2, 8),
            toggle("menu_evict", Config.MENU_EVICT),
            toggle("jar_dedupe", Config.JAR_DEDUPE),
            toggle("trim_scan", Config.TRIM_SCAN),
            toggle("freeze_textures", Config.FREEZE_TEXTURES),
            toggle("jei_light_search", Config.JEI_LIGHT_SEARCH)));
    }

    private static Tab create() {
        return new Tab("create", List.of(
            toggle("goggle_cull", Config.GOGGLE_CULL),
            slider("goggle_range", Config.GOGGLE_RANGE, 2, 32),
            toggle("create_particles_off", Config.CREATE_PARTICLES_OFF),
            toggle("sable_fix", Config.SABLE_FIX),
            toggle("cobblemon_lazy", Config.COBBLEMON_LAZY)));
    }

    private static Tab chip() {
        List<String> ids = new ArrayList<>(List.of(""));
        Device.chips().forEach(c -> ids.add(c.id()));
        return new Tab("chip", List.of(
            new Row.Info("androidopt.info.android", () -> Device.IS_ANDROID ? "Yes" : "No"),
            new Row.Info("androidopt.info.detected", () -> Device.detected().name()),
            new Row.Info("androidopt.info.active", () -> Device.chip().name()),
            new Row.Info("androidopt.info.distance", () -> String.valueOf(Device.chip().renderDistance())),
            new Row.Choice("androidopt.opt.chip_id", Config.CHIP_ID, ids, id -> Device.chips().stream()
                .filter(c -> c.id().equals(id)).map(Chip::name).findFirst().orElse("")),
            toggle("affinity", Config.AFFINITY)));
    }

    private static Tab hud() {
        return new Tab("hud", List.of(
            toggle("show_hud", Config.SHOW_HUD),
            toggle("hud_fps", Config.HUD_FPS),
            toggle("hud_ram", Config.HUD_RAM),
            toggle("hud_heat", Config.HUD_HEAT),
            toggle("hud_load", Config.HUD_LOAD),
            toggle("hud_chip", Config.HUD_CHIP),
            toggle("hud_freeze", Config.HUD_FREEZE),
            toggle("hud_frame", Config.HUD_FRAME),
            toggle("hud_discreet", Config.HUD_DISCREET),
            toggle("freeze_monitor", Config.FREEZE_MONITOR),
            new Row.Choice("androidopt.opt.hud_corner", Config.HUD_CORNER,
                Config.CORNERS,
                id -> net.minecraft.client.resources.language.I18n.get("androidopt.corner." + id)),
            slider("hud_offset", Config.HUD_OFFSET, 0, 200)));
    }

    private static Tab more() {
        return new Tab("more", List.of(
            toggle("ambient_off", Config.AMBIENT_OFF),
            toggle("update_check", Config.UPDATE_CHECK),
            toggle("verbose", Config.VERBOSE),
            toggle("force_desktop", Config.FORCE_DESKTOP)));
    }

    private static Row toggle(String name, net.neoforged.neoforge.common.ModConfigSpec.BooleanValue cfg) {
        return new Row.Toggle("androidopt.opt." + name, cfg);
    }

    private static Row slider(String name, net.neoforged.neoforge.common.ModConfigSpec.IntValue cfg, int min, int max) {
        return slider(name, cfg, min, max, false);
    }

    private static Row slider(String name, net.neoforged.neoforge.common.ModConfigSpec.IntValue cfg,
                              int min, int max, boolean auto) {
        return new Row.Slider("androidopt.opt." + name, cfg, min, max, auto);
    }
}
