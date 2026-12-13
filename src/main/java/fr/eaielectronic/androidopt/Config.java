package fr.eaielectronic.androidopt;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue FORCE_DESKTOP = B.define("forceDesktop", false);

    public static final ModConfigSpec.IntValue RENDER_DISTANCE;
    public static final ModConfigSpec.BooleanValue CLOUDS_OFF;
    public static final ModConfigSpec.BooleanValue SHADOWS_OFF;
    public static final ModConfigSpec.BooleanValue SMOOTH_LIGHT_OFF;
    public static final ModConfigSpec.BooleanValue MINIMAL_PARTICLES;
    public static final ModConfigSpec.IntValue MIPMAPS;
    public static final ModConfigSpec.BooleanValue HALVE_TEXTURES;
    public static final ModConfigSpec.BooleanValue WEATHER_OFF;

    public static final ModConfigSpec.IntValue BER_RANGE;
    public static final ModConfigSpec.BooleanValue SHOW_HUD;

    public static final ModConfigSpec.IntValue GC_SOFT;
    public static final ModConfigSpec.IntValue GC_CRITICAL;

    public static final ModConfigSpec.IntValue HEAT_WARN;
    public static final ModConfigSpec.IntValue HEAT_CRITICAL;

    public static final ModConfigSpec.BooleanValue UPDATE_CHECK;
    public static final ModConfigSpec.ConfigValue<String> IGNORED_VERSION;

    public static final ModConfigSpec SPEC;

    static {
        B.push("display");
        RENDER_DISTANCE = B.comment("0 = automatic from the chip").defineInRange("renderDistance", 0, 0, 32);
        CLOUDS_OFF = B.define("cloudsOff", true);
        SHADOWS_OFF = B.define("shadowsOff", true);
        SMOOTH_LIGHT_OFF = B.define("smoothLightOff", true);
        MINIMAL_PARTICLES = B.define("minimalParticles", true);
        MIPMAPS = B.defineInRange("mipmaps", 2, 0, 4);
        HALVE_TEXTURES = B.comment("Needs a restart").define("halveTextures", true);
        WEATHER_OFF = B.define("weatherOff", false);
        B.pop();

        B.push("performance");
        BER_RANGE = B.defineInRange("blockEntityRange", 48, 16, 128);
        SHOW_HUD = B.define("showHud", true);
        B.pop();

        B.push("memory");
        GC_SOFT = B.defineInRange("softPercent", 80, 50, 95);
        GC_CRITICAL = B.defineInRange("criticalPercent", 92, 70, 99);
        B.pop();

        B.push("thermal");
        HEAT_WARN = B.defineInRange("warnCelsius", 45, 35, 80);
        HEAT_CRITICAL = B.defineInRange("criticalCelsius", 60, 40, 90);
        B.pop();

        B.push("updates");
        UPDATE_CHECK = B.define("check", true);
        IGNORED_VERSION = B.define("ignoredVersion", "");
        B.pop();

        SPEC = B.build();
    }

    private Config() {}

    public static boolean active() {
        return SPEC.isLoaded() && (Device.IS_ANDROID || FORCE_DESKTOP.get());
    }
}
