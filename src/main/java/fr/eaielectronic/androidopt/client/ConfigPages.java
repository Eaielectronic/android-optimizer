package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.OptConfig;
import fr.eaielectronic.androidopt.SocDetector;
import fr.eaielectronic.androidopt.SocProfile;
import net.minecraft.network.chat.Component;

import static fr.eaielectronic.androidopt.client.OptConfigScreen.*;

final class ConfigPages {
    private final OptConfigScreen s;

    ConfigPages(OptConfigScreen s) {
        this.s = s;
    }

    void buildRender() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.row(lx, rx, y,       "androidopt.config.render_opts",  OptConfig.RENDER_OPTS,
                              "androidopt.config.disable_clouds",          OptConfig.DISABLE_CLOUDS);
        s.row(lx, rx, y+GAP,   "androidopt.config.disable_ao",              OptConfig.DISABLE_AMBIENT_OCCLUSION,
                              "androidopt.config.disable_entity_shadows",  OptConfig.DISABLE_ENTITY_SHADOWS);
        s.row(lx, rx, y+GAP*2, "androidopt.config.minimal_particles",        OptConfig.MINIMAL_PARTICLES,
                              "androidopt.config.create_particles_filter",  OptConfig.CREATE_PARTICLES_FILTER);
        s.row(lx, rx, y+GAP*3, "androidopt.config.render_scale",OptConfig.RENDER_SCALE_ENABLED,
                              "androidopt.config.show_hud",               OptConfig.SHOW_HUD);

        s.addIntSlider("androidopt.config.render_distance", OptConfig.RENDER_DISTANCE,
            2, 32, lx, y+GAP*4, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.mipmap_levels", OptConfig.MIPMAP_LEVELS,
            0, 4, rx, y+GAP*4, BTN_W, BTN_H);

        s.label(cx, y+GAP*6+4, tr("androidopt.ui.frame_budget", FrameBudgetManager.getBudgetLevelDisplay()));
    }

    void buildMemory() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.row(lx, rx, y,       "androidopt.config.memory_watchdog",  OptConfig.MEMORY_WATCHDOG,
                              "androidopt.config.texture_cache_evictor",    OptConfig.TEXTURE_CACHE_EVICTOR);
        s.row(lx, rx, y+GAP,   "androidopt.config.section_buffer_limit", OptConfig.SECTION_BUFFER_LIMIT,
                              "androidopt.config.ponder_cache_clear",  OptConfig.PONDER_CACHE_CLEAR);
        s.row(lx, rx, y+GAP*2, "androidopt.config.texture_downscale", OptConfig.TEXTURE_DOWNSCALE_ENABLED,
                              "androidopt.config.lazy_jei",        OptConfig.LAZY_JEI_INDEX);
        s.addToggle("androidopt.config.lazy_fonts", OptConfig.LAZY_FONTS, lx, y+GAP*3, BTN_W, BTN_H);
        s.addToggle("androidopt.config.nbt_offheap", OptConfig.NBT_OFFHEAP, rx, y+GAP*3, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.max_total_ram", OptConfig.MAX_TOTAL_RAM_MB,
            1500, 4096, cx - BTN_W / 2, y+GAP*4, BTN_W, BTN_H);

        s.addIntSlider("androidopt.config.gc_threshold", OptConfig.GC_THRESHOLD_PERCENT,
            50, 95, lx, y+GAP*5, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.gc_critical", OptConfig.GC_CRITICAL_PERCENT,
            70, 100, rx, y+GAP*5, BTN_W, BTN_H);

        Runtime rt = Runtime.getRuntime();
        long usedMB = (rt.totalMemory() - rt.freeMemory()) / (1024*1024);
        long maxMB  = rt.maxMemory() / (1024*1024);
        long budgetMB = s.getPending(OptConfig.MAX_TOTAL_RAM_MB);
        long safeXmx = budgetMB - 250;
        double ratio = (double) usedMB / maxMB;
        String heapColor = ratio < 0.7 ? "§a" : ratio < 0.85 ? "§e" : "§c";

        s.label(cx, y+GAP*6+4,  tr("androidopt.ui.heap", heapColor + usedMB + "§f/" + maxMB + " MB"));
        s.label(cx, y+GAP*6+16, tr("androidopt.ui.xmx_safe", String.valueOf(safeXmx)));
    }

    void buildCreate() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.row(lx, rx, y,       "androidopt.config.create_ber_culler",OptConfig.CREATE_BER_CULLER,
                              "androidopt.config.chunk_rebuild_throttler",      OptConfig.CHUNK_REBUILD_THROTTLER);
        s.row(lx, rx, y+GAP,   "androidopt.config.flywheel_buffer_culler",   OptConfig.FLYWHEEL_BUFFER_CULLER,
                              "androidopt.config.flywheel_backend_force", OptConfig.FLYWHEEL_BACKEND_FORCE);
        s.row(lx, rx, y+GAP*2, "androidopt.config.stopped_contraption_skip",  OptConfig.STOPPED_CONTRAPTION_SKIP,
                              "androidopt.config.fluid_render_culler",  OptConfig.FLUID_RENDER_CULLER);
        s.row(lx, rx, y+GAP*3, "androidopt.config.create_particles_filter",  OptConfig.CREATE_PARTICLES_FILTER,
                              "androidopt.config.kinetic_network_skip",     OptConfig.KINETIC_NETWORK_SKIP);
        s.addToggle("androidopt.config.contraption_cleanup", OptConfig.CONTRAPTION_MEMORY_CLEANUP, cx - BTN_W / 2, y+GAP*4, BTN_W, BTN_H);

        s.addIntSlider("androidopt.config.chunk_rebuilds_per_frame", OptConfig.CHUNK_REBUILDS_PER_FRAME,
            1, 16, cx - BTN_W / 2, y+GAP*5, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.ber_cull_distance", OptConfig.BER_CULL_DISTANCE,
            4, 64, lx, y+GAP*6, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.fluid_cull_distance", OptConfig.FLUID_CULL_DISTANCE,
            4, 64, rx, y+GAP*6, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.goggle_cull_distance", OptConfig.GOGGLE_CULL_DISTANCE,
            2, 32, cx - BTN_W / 2, y+GAP*7, BTN_W, BTN_H);

        s.label(cx, y+GAP*8+4,  tr("androidopt.ui.ber_culled", String.valueOf(CreateBerCuller.CULLED_POSITIONS.size())));
    }

    void buildSound() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.row(lx, rx, y,       "androidopt.config.ambient_sound_suppressor",           OptConfig.AMBIENT_SOUND_SUPPRESSOR,
                              "androidopt.config.weather_suppressor",             OptConfig.WEATHER_SUPPRESSOR);

        s.label(cx, y+GAP+4,   tr("androidopt.ui.sound_1"));
        s.label(cx, y+GAP+16,  tr("androidopt.ui.sound_2"));
        s.label(cx, y+GAP+28,  tr("androidopt.ui.sound_3"));

        boolean muted = AndroidVolumeDetector.isSystemMuted();
        s.label(cx, y+GAP+44,  tr("androidopt.ui.system_volume", muted ? tr("androidopt.ui.muted") : tr("androidopt.ui.on")));
    }

    void buildWorld() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.row(lx, rx, y,       "androidopt.config.entity_throttler", OptConfig.ENTITY_THROTTLER,
                              "androidopt.config.tick_skipper",OptConfig.TICK_SKIPPER);
        s.row(lx, rx, y+GAP,   "androidopt.config.chunk_unloader",            OptConfig.CHUNK_UNLOADER,
                              "androidopt.config.async_world_save",        OptConfig.ASYNC_WORLD_SAVE);
        s.row(lx, rx, y+GAP*2, "androidopt.config.server_be_tick_throttle",  OptConfig.SERVER_BE_TICK_THROTTLE,
                              "androidopt.config.sable_udp_fix",           OptConfig.SABLE_UDP_FIX);

        s.addIntSlider("androidopt.config.entity_throttle_distance", OptConfig.ENTITY_THROTTLE_DISTANCE,
            8, 128, lx, y+GAP*3, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.tick_skip_distance", OptConfig.TICK_SKIP_DISTANCE,
            8, 128, rx, y+GAP*3, BTN_W, BTN_H);

        String mode = ServerModeDetector.isSolo() ? tr("androidopt.ui.mode_solo")
                    : ServerModeDetector.isRemoteServer() ? tr("androidopt.ui.mode_remote") : tr("androidopt.ui.mode_unknown");
        s.label(cx, y+GAP*4+4, tr("androidopt.ui.mode", mode));
    }

    void buildSoc() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4;
        int y  = 44;

        SocProfile soc = SocDetector.DETECTED_PROFILE;
        boolean ok = SocDetector.detectionSucceeded;

        s.label(cx, y,      tr("androidopt.ui.soc_auto"));
        s.label(cx, y+10,   tr("androidopt.ui.soc_raw", SocDetector.rawSocName));
        s.label(cx, y+20,   tr("androidopt.ui.soc_profile", (ok ? "§a" : "§e") + soc.name));
        s.label(cx, y+30,   tr("androidopt.ui.soc_cores", soc.bigCoreCount + "× " + soc.bigCoreName
                        + " §7+ " + soc.littleCoreCount + "× " + soc.littleCoreName));
        s.label(cx, y+40,   tr("androidopt.ui.soc_mask", String.valueOf(soc.bigCoresMask)));
        s.label(cx, y+50,   tr("androidopt.ui.soc_recommended", String.valueOf(soc.renderDistance), String.valueOf(soc.gcThresholdPercent)));

        s.addToggle("androidopt.config.auto_apply_soc_profile",
            OptConfig.AUTO_APPLY_SOC_PROFILE, cx - BTN_W / 2, y + 64, BTN_W, BTN_H);

        s.addBtn(cx - 75, y + 88, 150, BTN_H, tr("androidopt.ui.apply_now"), b -> {
            SocDetector.applyRecommendedSettings();
            b.setMessage(Component.literal(tr("androidopt.ui.applied")));
        });

        s.label(cx, y + 114, tr("androidopt.ui.soc_manual"));
        int btnY = y + 126;
        int col  = 0;
        int rx   = cx + 4;
        for (SocProfile p : SocDetector.ALL_PROFILES) {
            if (p.id.startsWith("generic")) continue;
            if (btnY > s.height - 50) break;
            boolean current = p.id.equals(soc.id);
            int bx = col == 0 ? lx : rx;
            final SocProfile fp = p;
            s.addBtn(bx, btnY, BTN_W, BTN_H - 2,
                (current ? "§a▶ " : "§7  ") + p.name,
                b -> { OptConfig.MANUAL_SOC_ID.set(fp.id); s.init(); });
            col++;
            if (col >= 2) { col = 0; btnY += GAP - 2; }
        }
    }

    void buildDoc() {
        int cx = s.width / 2;
        int y = 44;

        s.label(cx, y, tr("androidopt.ui.doc_title"));
        y += 16;
        s.label(cx, y, tr("androidopt.ui.doc_1_t"));
        s.label(cx, y + 10, tr("androidopt.ui.doc_1"));
        y += 26;
        s.label(cx, y, tr("androidopt.ui.doc_2_t"));
        s.label(cx, y + 10, tr("androidopt.ui.doc_2"));
        y += 26;
        s.label(cx, y, tr("androidopt.ui.doc_3_t"));
        s.label(cx, y + 10, tr("androidopt.ui.doc_3"));
        y += 26;
        s.label(cx, y, tr("androidopt.ui.doc_4_t"));
        s.label(cx, y + 10, tr("androidopt.ui.doc_4"));
        y += 26;
        s.label(cx, y, tr("androidopt.ui.doc_5_t"));
        s.label(cx, y + 10, tr("androidopt.ui.doc_5"));
    }

    void buildThermal() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.addToggle("androidopt.config.thermal_monitor", OptConfig.THERMAL_MONITOR, cx - BTN_W / 2, y, BTN_W, BTN_H);

        s.addIntSlider("androidopt.config.thermal_warning", OptConfig.THERMAL_WARNING_TEMP,
            35, 99, lx, y+GAP*2, BTN_W, BTN_H);
        s.addIntSlider("androidopt.config.thermal_critical", OptConfig.THERMAL_CRITICAL_TEMP,
            40, 99, rx, y+GAP*2, BTN_W, BTN_H);

        s.label(cx, y+GAP*4, tr("androidopt.ui.temperature", ThermalMonitor.getHudDisplay()));
    }

    void buildDiag() {
        int cx = s.width / 2;
        int lx = cx - BTN_W - 4, rx = cx + 4;
        int y  = 44;

        s.row(lx, rx, y,       "androidopt.config.freeze_debugger",       OptConfig.FREEZE_DEBUGGER,
                              "androidopt.config.debug_verbose_log",    OptConfig.DEBUG_VERBOSE_LOG);
        y += GAP;

        s.label(cx, y, tr("androidopt.ui.hud_section"));
        y += 12;

        s.row(lx, rx, y,       "androidopt.config.hud_show_fps",                OptConfig.HUD_SHOW_FPS,
                              "androidopt.config.hud_show_heap",           OptConfig.HUD_SHOW_HEAP);
        s.row(lx, rx, y+GAP,   "androidopt.config.hud_show_budget",       OptConfig.HUD_SHOW_BUDGET,
                              "androidopt.config.hud_show_soc",         OptConfig.HUD_SHOW_SOC);
        s.row(lx, rx, y+GAP*2, "androidopt.config.hud_show_optims",       OptConfig.HUD_SHOW_OPTIMS,
                              "androidopt.config.hud_show_freeze",       OptConfig.HUD_SHOW_FREEZE);
        y += GAP*3 - 4;

        s.label(cx, y, FreezeDebugger.getHudSummary());

        Runtime rt = Runtime.getRuntime();
        long usedMB = (rt.totalMemory() - rt.freeMemory()) / (1024*1024);
        long maxMB  = rt.maxMemory() / (1024*1024);
        int pct = (int) ((usedMB * 100) / maxMB);
        String mode = ServerModeDetector.isSolo() ? tr("androidopt.ui.mode_solo")
                    : ServerModeDetector.isRemoteServer() ? tr("androidopt.ui.mode_remote") : tr("androidopt.ui.mode_unknown");

        s.label(cx, y+12, tr("androidopt.ui.heap_line", String.valueOf(usedMB), String.valueOf(maxMB), String.valueOf(pct), mode));
    }
}
