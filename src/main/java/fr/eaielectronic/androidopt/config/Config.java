package fr.eaielectronic.androidopt.config;

import fr.eaielectronic.androidopt.device.Device;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue FORCE_DESKTOP;
    public static final ModConfigSpec.BooleanValue RENDER_TWEAKS;
    public static final ModConfigSpec.ConfigValue<String> CHIP_ID;

    public static final ModConfigSpec.IntValue RENDER_DISTANCE;
    public static final ModConfigSpec.IntValue ENTITY_DISTANCE;
    public static final ModConfigSpec.BooleanValue CLOUDS_OFF;
    public static final ModConfigSpec.BooleanValue SHADOWS_OFF;
    public static final ModConfigSpec.BooleanValue SMOOTH_LIGHT_OFF;
    public static final ModConfigSpec.BooleanValue MINIMAL_PARTICLES;
    public static final ModConfigSpec.IntValue MIPMAPS;
    public static final ModConfigSpec.BooleanValue HALVE_TEXTURES;
    public static final ModConfigSpec.BooleanValue WEATHER_OFF;

    public static final ModConfigSpec.BooleanValue BER_CULL;
    public static final ModConfigSpec.IntValue BER_RANGE;
    public static final ModConfigSpec.BooleanValue UPLOAD_THROTTLE;
    public static final ModConfigSpec.IntValue UPLOADS_PER_FRAME;
    public static final ModConfigSpec.BooleanValue AFFINITY;
    public static final ModConfigSpec.IntValue ANIMATION_BLEND;
    public static final ModConfigSpec.IntValue AMBIENT_TICKS;

    public static final ModConfigSpec.BooleanValue WATCHDOG;
    public static final ModConfigSpec.BooleanValue FORCE_GC;
    public static final ModConfigSpec.IntValue GC_SOFT;
    public static final ModConfigSpec.IntValue GC_CRITICAL;
    public static final ModConfigSpec.IntValue GC_INTERVAL;
    public static final ModConfigSpec.IntValue RAM_BUDGET;
    public static final ModConfigSpec.BooleanValue BUFFER_LIMIT;
    public static final ModConfigSpec.IntValue SECTION_BUFFERS;
    public static final ModConfigSpec.BooleanValue MENU_EVICT;
    public static final ModConfigSpec.BooleanValue JAR_DEDUPE;
    public static final ModConfigSpec.BooleanValue TRIM_SCAN;
    public static final ModConfigSpec.BooleanValue FREEZE_TEXTURES;
    public static final ModConfigSpec.BooleanValue JEI_LIGHT_SEARCH;

    public static final ModConfigSpec.BooleanValue GOGGLE_CULL;
    public static final ModConfigSpec.IntValue GOGGLE_RANGE;
    public static final ModConfigSpec.BooleanValue CREATE_PARTICLES_OFF;

    public static final ModConfigSpec.BooleanValue AMBIENT_OFF;
    public static final ModConfigSpec.BooleanValue SABLE_FIX;
    public static final ModConfigSpec.BooleanValue COBBLEMON_LAZY;

    public static final ModConfigSpec.BooleanValue THERMAL;
    public static final ModConfigSpec.IntValue HEAT_WARN;
    public static final ModConfigSpec.IntValue HEAT_CRITICAL;

    public static final ModConfigSpec.BooleanValue SHOW_HUD;
    public static final ModConfigSpec.BooleanValue HUD_FPS;
    public static final ModConfigSpec.BooleanValue HUD_RAM;
    public static final ModConfigSpec.BooleanValue HUD_HEAT;
    public static final ModConfigSpec.BooleanValue HUD_LOAD;
    public static final ModConfigSpec.BooleanValue HUD_CHIP;
    public static final ModConfigSpec.BooleanValue HUD_FREEZE;
    public static final ModConfigSpec.BooleanValue HUD_FRAME;
    public static final ModConfigSpec.BooleanValue HUD_DISCREET;
    public static final ModConfigSpec.BooleanValue FREEZE_MONITOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_CORNER;
    public static final ModConfigSpec.IntValue HUD_OFFSET;

    public static final ModConfigSpec.BooleanValue UPDATE_CHECK;
    public static final ModConfigSpec.ConfigValue<String> IGNORED_VERSION;
    public static final ModConfigSpec.BooleanValue VERBOSE;

    public static final java.util.List<String> CORNERS = java.util.List.of("top_left", "top_right", "bottom_left", "bottom_right");
    public static final ModConfigSpec SPEC;

    static {
        B.push("general");
        FORCE_DESKTOP = B.define("forceDesktop", false);
        RENDER_TWEAKS = B.define("renderTweaks", true);
        CHIP_ID = B.comment("Empty = detected chip").define("chipId", "");
        B.pop();

        B.push("display");
        RENDER_DISTANCE = B.comment("0 = from the chip").defineInRange("renderDistance", 0, 0, 32);
        ENTITY_DISTANCE = B.comment("Percent of vanilla").defineInRange("entityDistance", 50, 50, 200);
        CLOUDS_OFF = B.define("cloudsOff", true);
        SHADOWS_OFF = B.define("shadowsOff", true);
        SMOOTH_LIGHT_OFF = B.define("smoothLightOff", true);
        MINIMAL_PARTICLES = B.define("minimalParticles", true);
        MIPMAPS = B.defineInRange("mipmaps", 2, 0, 4);
        HALVE_TEXTURES = B.comment("Needs a restart").define("halveTextures", true);
        WEATHER_OFF = B.define("weatherOff", false);
        B.pop();

        B.push("performance");
        BER_CULL = B.define("blockEntityCull", true);
        BER_RANGE = B.defineInRange("blockEntityRange", 48, 16, 128);
        UPLOAD_THROTTLE = B.define("uploadThrottle", true);
        UPLOADS_PER_FRAME = B.defineInRange("uploadsPerFrame", 4, 1, 16);
        AFFINITY = B.define("bigCoreAffinity", true);
        AMBIENT_TICKS = B.comment("Ticks between ambient block effects, 1 = vanilla").defineInRange("ambientTicks", 2, 1, 4);
        ANIMATION_BLEND = B.comment("Ticks between animated texture blends, 0 = no blending").defineInRange("animationBlendTicks", 2, 0, 8);
        B.pop();

        B.push("memory");
        WATCHDOG = B.define("watchdog", true);
        FORCE_GC = B.comment("Force a full GC when the heap stays critical, causes long pauses").define("forceGc", false);
        GC_SOFT = B.defineInRange("softPercent", 80, 50, 95);
        GC_CRITICAL = B.defineInRange("criticalPercent", 92, 70, 99);
        GC_INTERVAL = B.comment("Ticks between checks").defineInRange("checkTicks", 100, 20, 1200);
        RAM_BUDGET = B.comment("MB the game may use, native overhead included").defineInRange("ramBudgetMb", 4096, 1500, 8192);
        BUFFER_LIMIT = B.define("bufferLimit", true);
        SECTION_BUFFERS = B.defineInRange("sectionBuffers", 4, 2, 8);
        MENU_EVICT = B.define("menuEvict", true);
        JAR_DEDUPE = B.comment("Drop duplicate nested jar copies").define("jarDedupe", true);
        TRIM_SCAN = B.comment("Drop mod scan data after loading").define("trimScanData", true);
        FREEZE_TEXTURES = B.comment("Compress sprite pixels after upload, needs a restart").define("freezeTextures", true);
        JEI_LIGHT_SEARCH = B.comment("Turn off JEI tooltip search").define("jeiLightSearch", true);
        B.pop();

        B.push("create");
        GOGGLE_CULL = B.define("goggleCull", true);
        GOGGLE_RANGE = B.defineInRange("goggleRange", 8, 2, 32);
        CREATE_PARTICLES_OFF = B.define("createParticlesOff", true);
        B.pop();

        B.push("world");
        AMBIENT_OFF = B.define("ambientOff", true);
        SABLE_FIX = B.define("sableFix", true);
        COBBLEMON_LAZY = B.comment("Load Cobblemon models and animations on first use, needs a restart").define("cobblemonLazy", true);
        B.pop();

        B.push("thermal");
        THERMAL = B.define("enabled", true);
        HEAT_WARN = B.defineInRange("warnCelsius", 45, 35, 80);
        HEAT_CRITICAL = B.defineInRange("criticalCelsius", 60, 40, 90);
        B.pop();

        B.push("hud");
        SHOW_HUD = B.comment("Toggled by the HUD key").define("show", false);
        HUD_FPS = B.define("fps", true);
        HUD_RAM = B.define("ram", true);
        HUD_HEAT = B.define("heat", true);
        HUD_LOAD = B.define("load", true);
        HUD_CHIP = B.define("chip", false);
        HUD_FREEZE = B.define("freezes", false);
        HUD_FRAME = B.comment("World render time per frame").define("frameTime", true);
        HUD_DISCREET = B.comment("Small text without background").define("discreet", true);
        FREEZE_MONITOR = B.define("freezeMonitor", true);
        HUD_CORNER = B.define("corner", "bottom_right", o -> o instanceof String c && CORNERS.contains(c));
        HUD_OFFSET = B.comment("Pixels away from the corner").defineInRange("offset", 0, 0, 200);
        B.pop();

        B.push("misc");
        UPDATE_CHECK = B.define("updateCheck", true);
        IGNORED_VERSION = B.define("ignoredVersion", "");
        VERBOSE = B.define("verboseLog", false);
        B.pop();

        SPEC = B.build();
    }

    private Config() {}

    public static boolean active() {
        return SPEC.isLoaded() && (Device.IS_ANDROID || FORCE_DESKTOP.get());
    }
}
