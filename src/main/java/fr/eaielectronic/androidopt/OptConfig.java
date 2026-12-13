package fr.eaielectronic.androidopt;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;


public class OptConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue FORCE_ENABLE;
    public static final ModConfigSpec.ConfigValue<String> MANUAL_SOC_ID;
    public static final ModConfigSpec.BooleanValue AUTO_APPLY_SOC_PROFILE;

    public static final ModConfigSpec.BooleanValue RENDER_OPTS;
    public static final ModConfigSpec.IntValue     RENDER_DISTANCE;
    public static final ModConfigSpec.BooleanValue DISABLE_CLOUDS;
    public static final ModConfigSpec.BooleanValue DISABLE_AMBIENT_OCCLUSION;
    public static final ModConfigSpec.BooleanValue DISABLE_ENTITY_SHADOWS;
    public static final ModConfigSpec.BooleanValue MINIMAL_PARTICLES;
    public static final ModConfigSpec.IntValue     MIPMAP_LEVELS;

    public static final ModConfigSpec.BooleanValue MEMORY_WATCHDOG;
    public static final ModConfigSpec.IntValue     GC_THRESHOLD_PERCENT;
    public static final ModConfigSpec.IntValue     GC_CRITICAL_PERCENT;     // NEW
    public static final ModConfigSpec.IntValue     GC_CHECK_INTERVAL;
    public static final ModConfigSpec.BooleanValue TEXTURE_CACHE_EVICTOR;
    public static final ModConfigSpec.BooleanValue SECTION_BUFFER_LIMIT;
    public static final ModConfigSpec.BooleanValue PONDER_CACHE_CLEAR;      // NEW
    public static final ModConfigSpec.BooleanValue TEXTURE_DOWNSCALE_ENABLED;
    public static final ModConfigSpec.IntValue     MAX_TOTAL_RAM_MB;        // NEW
    public static final ModConfigSpec.BooleanValue LAZY_JEI_INDEX;          // NEW
    public static final ModConfigSpec.BooleanValue LAZY_FONTS;              // NEW
    public static final ModConfigSpec.BooleanValue NBT_OFFHEAP;             // NEW

    public static final ModConfigSpec.BooleanValue ENTITY_THROTTLER;
    public static final ModConfigSpec.IntValue     ENTITY_THROTTLE_DISTANCE; // NEW
    public static final ModConfigSpec.BooleanValue TICK_SKIPPER;
    public static final ModConfigSpec.IntValue     TICK_SKIP_DISTANCE;      // NEW
    public static final ModConfigSpec.BooleanValue SERVER_BE_TICK_THROTTLE;  // NEW

    public static final ModConfigSpec.BooleanValue CREATE_BER_CULLER;
    public static final ModConfigSpec.IntValue     BER_CULL_DISTANCE;       // NEW
    public static final ModConfigSpec.BooleanValue CHUNK_REBUILD_THROTTLER;
    public static final ModConfigSpec.IntValue     CHUNK_REBUILDS_PER_FRAME;
    public static final ModConfigSpec.BooleanValue RENDER_SCALE_ENABLED;
    public static final ModConfigSpec.BooleanValue CREATE_PARTICLES_FILTER;
    public static final ModConfigSpec.BooleanValue STOPPED_CONTRAPTION_SKIP;
    public static final ModConfigSpec.BooleanValue FLYWHEEL_BUFFER_CULLER;
    public static final ModConfigSpec.BooleanValue FLYWHEEL_BACKEND_FORCE;
    public static final ModConfigSpec.BooleanValue FLUID_RENDER_CULLER;
    public static final ModConfigSpec.IntValue     FLUID_CULL_DISTANCE;     // NEW
    public static final ModConfigSpec.IntValue     GOGGLE_CULL_DISTANCE;    // NEW
    public static final ModConfigSpec.BooleanValue KINETIC_NETWORK_SKIP;
    public static final ModConfigSpec.BooleanValue CONTRAPTION_MEMORY_CLEANUP;

    public static final ModConfigSpec.BooleanValue AMBIENT_SOUND_SUPPRESSOR; // NEW

    public static final ModConfigSpec.BooleanValue WEATHER_SUPPRESSOR;
    public static final ModConfigSpec.BooleanValue CHUNK_UNLOADER;
    public static final ModConfigSpec.BooleanValue ASYNC_WORLD_SAVE;
    public static final ModConfigSpec.BooleanValue SHOW_HUD;
    public static final ModConfigSpec.BooleanValue SABLE_UDP_FIX;

    public static final ModConfigSpec.BooleanValue THERMAL_MONITOR;
    public static final ModConfigSpec.IntValue     THERMAL_WARNING_TEMP;
    public static final ModConfigSpec.IntValue     THERMAL_CRITICAL_TEMP;

    public static final ModConfigSpec.BooleanValue FREEZE_DEBUGGER;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_FPS;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_HEAP;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_BUDGET;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_SOC;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_OPTIMS;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_FREEZE;
    public static final ModConfigSpec.BooleanValue DEBUG_VERBOSE_LOG;
    public static final ModConfigSpec.BooleanValue UPDATE_CHECK;
    public static final ModConfigSpec.ConfigValue<String> IGNORED_VERSION;

    public static final ModConfigSpec.IntValue     NATIVE_GL_GPU_BUDGET_PERCENT;
    public static final ModConfigSpec.BooleanValue NATIVE_GL_TEX_COMPRESS;
    public static final ModConfigSpec.BooleanValue NATIVE_GL_VERTEX_QUANT;
    public static final ModConfigSpec.BooleanValue NATIVE_GL_OFF_HEAP_ENABLED;
    public static final ModConfigSpec.IntValue     NATIVE_GL_OFF_HEAP_SIZE_MB;
    public static final ModConfigSpec.BooleanValue NATIVE_GL_SHADER_COMPILER;
    public static final ModConfigSpec.BooleanValue NATIVE_GL_GL_INTERCEPTOR;
    public static final ModConfigSpec.BooleanValue NATIVE_GL_ASYNC_BUFFERS;

    static {
        BUILDER.comment("Android Optimizer configuration");

        BUILDER.comment("=== GLOBAL ===");
        FORCE_ENABLE = BUILDER
            .comment("Run every optimization even on a desktop PC.",
                     "Only useful for testing; leave false on a phone (Android is detected automatically).")
            .define("forceEnable", false);

        MANUAL_SOC_ID = BUILDER
            .comment("Chip profile used for recommended settings. 'auto' detects your phone's chip.",
                     "Choices: snapdragon_865, snapdragon_888, snapdragon_8gen1, snapdragon_8gen2, snapdragon_8gen3,",
                     "dimensity_1200, dimensity_9000, exynos_2100, exynos_2200, kirin_990, generic_arm64_high, generic_arm64_mid.")
            .define("manualSocId", "auto");

        AUTO_APPLY_SOC_PROFILE = BUILDER
            .comment("At startup, overwrite render distance and GC threshold with the values recommended for your chip.",
                     "Leave off if you want to keep your own values.")
            .define("autoApplySocProfile", false);

        BUILDER.push("render");
        RENDER_OPTS = BUILDER
            .comment("Master switch for the startup render tweaks below (clouds, AO, shadows, particles, mipmaps, render distance).")
            .define("enabled", true);
        RENDER_DISTANCE = BUILDER
            .comment("Render distance forced at startup, in chunks. 0 = keep your own setting.",
                     "Lower values give many more FPS on phones.")
            .defineInRange("renderDistance", 4, 0, 32);
        DISABLE_CLOUDS = BUILDER
            .comment("Turn off cloud rendering. Saves GPU time with no gameplay effect.")
            .define("disableClouds", true);
        DISABLE_AMBIENT_OCCLUSION = BUILDER
            .comment("Turn off smooth lighting (ambient occlusion). Blocks look flatter but render faster.")
            .define("disableAmbientOcclusion", true);
        DISABLE_ENTITY_SHADOWS = BUILDER
            .comment("Turn off the dark circle drawn under mobs and players.")
            .define("disableEntityShadows", true);
        MINIMAL_PARTICLES = BUILDER
            .comment("Set the particle setting to Minimal and filter Create particles (smoke, dust, sparks).")
            .define("minimalParticles", true);
        MIPMAP_LEVELS = BUILDER
            .comment("Mipmap levels. 0 = off (recommended on mobile). Higher looks smoother at a distance but uses more GPU memory.")
            .defineInRange("mipmapLevels", 0, 0, 4);
        BUILDER.pop();

        BUILDER.push("memory");
        MEMORY_WATCHDOG = BUILDER
            .comment("Master switch for memory monitoring. When heap usage gets high it clears caches before the game freezes.")
            .define("enabled", true);
        GC_THRESHOLD_PERCENT = BUILDER
            .comment("Heap usage (%) at which caches are purged in the background.",
                     "Lower = purges more often but smaller pauses. 75 is good for 2.6 GB of heap.")
            .defineInRange("gcThresholdPercent", 75, 50, 95);
        GC_CRITICAL_PERCENT = BUILDER
            .comment("Emergency heap usage (%). At this level a blocking garbage collection is forced to avoid an out-of-memory crash.",
                     "The game may freeze for a moment when it triggers.")
            .defineInRange("gcCriticalPercent", 88, 70, 100);
        GC_CHECK_INTERVAL = BUILDER
            .comment("How often heap usage is checked, in ticks (20 ticks = 1 second). 100 = every 5 seconds.")
            .defineInRange("gcCheckInterval", 100, 20, 1200);
        TEXTURE_CACHE_EVICTOR = BUILDER
            .comment("Every 2 minutes, free a few rarely used menu textures (world presets, title screen, demo).",
                     "Saves a little RAM. Never touches block or item textures.")
            .define("textureCacheEvictor", true);
        SECTION_BUFFER_LIMIT = BUILDER
            .comment("Limit the chunk-building buffer pool to 4 buffers instead of 12.",
                     "Saves about 80 MB of RAM; chunks may appear slightly slower.")
            .define("sectionBufferLimit", true);
        PONDER_CACHE_CLEAR = BUILDER
            .comment("Clear the cached Create Ponder scenes at startup. Saves 30-80 MB; Ponder still works.")
            .define("ponderCacheClear", true);
        TEXTURE_DOWNSCALE_ENABLED = BUILDER
            .comment("Halve the resolution of block and item textures larger than 16x16 when loading.",
                     "Saves 150-300 MB of GPU memory. Textures look blurrier; takes effect after restarting the game.")
            .define("textureDownscale", true);
        LAZY_JEI_INDEX = BUILDER
            .comment("Build the JEI item index in the background instead of at startup. Faster launch, lower memory use.")
            .define("lazyJeiIndex", true);
        LAZY_FONTS = BUILDER
            .comment("Load Unicode font glyph pages only when they are first needed.")
            .define("lazyFonts", true);
        NBT_OFFHEAP = BUILDER
            .comment("Compress the data of distant entities and store it outside the Java heap to reduce garbage collection work.")
            .define("nbtOffheap", true);
        BUILDER.pop();

        BUILDER.push("ram_budget");
        MAX_TOTAL_RAM_MB = BUILDER
            .comment("Total RAM (MB) the game may use, including about 250 MB of native overhead.",
                     "Example: 2700 gives an effective Java heap of about 2450 MB. Do not exceed 2700 on a 6 GB phone.")
            .defineInRange("maxTotalRamMB", 2700, 1500, 4096);
        BUILDER.pop();

        BUILDER.push("entities");
        ENTITY_THROTTLER = BUILDER
            .comment("Freeze animations of mobs that are far away to save CPU.")
            .define("entityThrottler", true);
        ENTITY_THROTTLE_DISTANCE = BUILDER
            .comment("Distance in blocks beyond which mob animations are frozen.")
            .defineInRange("entityThrottleDistance", 32, 8, 128);
        TICK_SKIPPER = BUILDER
            .comment("Update far-away block entities (machines, chests...) less often on the client.")
            .define("tickSkipper", true);
        TICK_SKIP_DISTANCE = BUILDER
            .comment("Distance in blocks beyond which block entities are updated less often.")
            .defineInRange("tickSkipDistance", 24, 8, 128);
        SERVER_BE_TICK_THROTTLE = BUILDER
            .comment("Singleplayer only: tick block entities farther than 24 blocks at a quarter of the normal rate.",
                     "Reduces CPU load of big bases but far machines run slower.")
            .define("serverBeTickThrottle", true);
        BUILDER.pop();

        BUILDER.push("create");
        CREATE_BER_CULLER = BUILDER
            .comment("Stop drawing block entities (including Create machines) farther than the cull distance.",
                     "Big FPS gain in large Create bases; far machines will not visibly move.")
            .define("createBerCuller", true);
        BER_CULL_DISTANCE = BUILDER
            .comment("Distance in blocks beyond which block entities are hidden. Lower = more FPS, but machines stop animating sooner.")
            .defineInRange("berCullDistance", 12, 4, 64);
        CHUNK_REBUILD_THROTTLER = BUILDER
            .comment("Limit how many chunk meshes are rebuilt per frame. Removes micro-freezes caused by moving machines.")
            .define("chunkRebuildThrottler", true);
        CHUNK_REBUILDS_PER_FRAME = BUILDER
            .comment("Maximum chunk rebuilds per frame. 1 is best on mobile; 4-8 on desktop.",
                     "Lower = fewer freezes but chunks update more slowly.")
            .defineInRange("chunkRebuildsPerFrame", 1, 1, 16);
        CREATE_PARTICLES_FILTER = BUILDER
            .comment("Hide Create particles (smoke, dust, sparks). Vanilla particles are not affected.")
            .define("createParticlesFilter", true);
        STOPPED_CONTRAPTION_SKIP = BUILDER
            .comment("Skip drawing Create contraptions that are not moving, only when the frame budget is LOW or CRITICAL.")
            .define("stoppedContraptionSkip", true);
        FLYWHEEL_BUFFER_CULLER = BUILDER
            .comment("Every 60 seconds, release Flywheel GPU buffers of machines outside render distance. Saves 50-100 MB of GPU memory.")
            .define("flywheelBufferCuller", true);
        FLYWHEEL_BACKEND_FORCE = BUILDER
            .comment("Force the Flywheel Instancing backend on Android so Create does not fall back to slow vanilla rendering.")
            .define("flywheelBackendForce", true);
        FLUID_RENDER_CULLER = BUILDER
            .comment("Stop drawing fluids inside Create pipes and tanks beyond the fluid cull distance.")
            .define("fluidRenderCuller", true);
        FLUID_CULL_DISTANCE = BUILDER
            .comment("Distance in blocks beyond which Create fluids are not drawn.")
            .defineInRange("fluidCullDistance", 12, 4, 64);
        GOGGLE_CULL_DISTANCE = BUILDER
            .comment("Distance in blocks beyond which Engineer's Goggles overlays are hidden (text is unreadable farther away on a phone).")
            .defineInRange("goggleCullDistance", 8, 2, 32);
        KINETIC_NETWORK_SKIP = BUILDER
            .comment("Singleplayer only: skip stress recalculation for far-away kinetic networks. Saves 5-15% CPU.")
            .define("kineticNetworkSkip", true);
        RENDER_SCALE_ENABLED = BUILDER
            .comment("Render the world at 75% resolution and upscale it. +40-60% FPS but slightly blurry.",
                     "Off by default because it can break the GUI on desktop.")
            .define("renderScale", false);
        CONTRAPTION_MEMORY_CLEANUP = BUILDER
            .comment("Free the virtual world of stopped contraptions (Create 6.x / Sable). Saves 30-80 MB of RAM per machine.")
            .define("contraptionMemoryCleanup", true);
        BUILDER.pop();

        BUILDER.push("sound");
        AMBIENT_SOUND_SUPPRESSOR = BUILDER
            .comment("Mute ambient sounds (cave noises, rain) and lower music to 30%. Reduces CPU load.",
                     "Changes your Minecraft volume options.")
            .define("ambientSoundSuppressor", true);
        BUILDER.pop();

        BUILDER.push("misc");
        WEATHER_SUPPRESSOR = BUILDER
            .comment("Do not draw rain and snow on the client.")
            .define("weatherSuppressor", true);
        CHUNK_UNLOADER = BUILDER
            .comment("Every 90 seconds, free chunks that are out of range.")
            .define("chunkUnloader", true);
        ASYNC_WORLD_SAVE = BUILDER
            .comment("Run autosave on a separate thread so the game does not freeze during saves (singleplayer).")
            .define("asyncWorldSave", true);
        SHOW_HUD = BUILDER
            .comment("Show the in-game overlay with FPS, memory, frame budget and optimization states.")
            .define("showHud", true);
        SABLE_UDP_FIX = BUILDER
            .comment("Disable Sable's experimental UDP handshake that can freeze the game for 200-300 ms when it fails.")
            .define("sableUdpFix", true);
        BUILDER.pop();

        BUILDER.push("thermal");
        THERMAL_MONITOR = BUILDER
            .comment("Watch the CPU temperature and lower rendering effort when the phone overheats.")
            .define("thermalMonitor", true);
        THERMAL_WARNING_TEMP = BUILDER
            .comment("Temperature (°C) at which the frame budget drops to REDUCED.")
            .defineInRange("thermalWarningTemp", 55, 35, 99);
        THERMAL_CRITICAL_TEMP = BUILDER
            .comment("Temperature (°C) at which the frame budget drops to CRITICAL.")
            .defineInRange("thermalCriticalTemp", 65, 40, 99);
        BUILDER.pop();

        BUILDER.push("debug");
        FREEZE_DEBUGGER = BUILDER
            .comment("Log every freeze with its likely cause (GC or rendering) to latest.log and the HUD.")
            .define("freezeDebugger", true);
        HUD_SHOW_FPS = BUILDER
            .comment("Show FPS in the HUD.")
            .define("hudShowFps", true);
        HUD_SHOW_HEAP = BUILDER
            .comment("Show memory (heap) usage in the HUD.")
            .define("hudShowHeap", true);
        HUD_SHOW_BUDGET = BUILDER
            .comment("Show the current frame budget level (NORMAL / REDUCED / LOW / CRITICAL) in the HUD.")
            .define("hudShowBudget", true);
        HUD_SHOW_SOC = BUILDER
            .comment("Show the detected chip and mode in the HUD.")
            .define("hudShowSoc", true);
        HUD_SHOW_OPTIMS = BUILDER
            .comment("Show which optimizations are ON or OFF in the HUD.")
            .define("hudShowOptims", true);
        HUD_SHOW_FREEZE = BUILDER
            .comment("Show freeze statistics (count, worst freeze, heap %) in the HUD.")
            .define("hudShowFreeze", false);
        DEBUG_VERBOSE_LOG = BUILDER
            .comment("Write detailed logs for every optimization. Very noisy; keep off during normal play.")
            .define("verboseLog", false);
        BUILDER.pop();

        BUILDER.push("updates");
        UPDATE_CHECK = BUILDER
            .comment("Check for a new version on the title screen.")
            .define("updateCheck", true);
        IGNORED_VERSION = BUILDER
            .comment("Version the player chose not to be reminded about.")
            .define("ignoredVersion", "");
        BUILDER.pop();

        BUILDER.push("native_engine");
        NATIVE_GL_GPU_BUDGET_PERCENT = BUILDER
            .comment("Share of unified memory the native engine may use for GPU resources (%).")
            .defineInRange("gpuBudgetPercent", 75, 10, 100);
        NATIVE_GL_TEX_COMPRESS = BUILDER
            .comment("Native engine: compress uploaded textures with ETC2/ASTC to save GPU memory.")
            .define("texCompress", true);
        NATIVE_GL_VERTEX_QUANT = BUILDER
            .comment("Native engine: store vertices in a compact format to save memory.")
            .define("vertexQuant", true);
        NATIVE_GL_OFF_HEAP_ENABLED = BUILDER
            .comment("Native engine: use a native memory arena for image and vertex buffers, easing pressure on the Java garbage collector.")
            .define("offHeapEnabled", true);
        NATIVE_GL_OFF_HEAP_SIZE_MB = BUILDER
            .comment("Size of the native memory arena in MB. Lower it if the game crashes at startup.")
            .defineInRange("offHeapSizeMB", 150, 50, 500);
        NATIVE_GL_SHADER_COMPILER = BUILDER
            .comment("Native engine: compile shaders in the background.")
            .define("shaderCompiler", true);
        NATIVE_GL_GL_INTERCEPTOR = BUILDER
            .comment("Native engine: intercept low-level OpenGL calls (texture uploads) for optimization.")
            .define("glInterceptor", true);
        NATIVE_GL_ASYNC_BUFFERS = BUILDER
            .comment("Native engine: send chunk buffers to the GPU asynchronously.")
            .define("asyncBuffers", true);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    
    public static boolean isActive() {
        return AndroidDetector.IS_ANDROID || FORCE_ENABLE.get();
    }

    private OptConfig() {}
}
