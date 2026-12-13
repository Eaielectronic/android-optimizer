package fr.eaielectronic.androidopt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Device {
    public record Soc(String name, int renderDistance, int gcPercent) {}

    public static final boolean IS_ANDROID = detectAndroid();
    private static final Soc GENERIC = new Soc("Generic ARM64", 6, 80);
    private static Soc soc;

    private Device() {}

    public static synchronized Soc soc() {
        if (soc == null) soc = IS_ANDROID ? detectSoc() : GENERIC;
        return soc;
    }

    private static boolean detectAndroid() {
        String info = (System.getProperty("os.version", "") + System.getProperty("java.vendor", "")
            + System.getProperty("java.vm.name", "")).toLowerCase();
        return info.contains("android") || info.contains("dalvik");
    }

    private static Soc detectSoc() {
        String id = (prop("ro.soc.model") + " " + prop("ro.hardware") + " " + prop("ro.board.platform")
            + " " + cpuInfo()).toLowerCase();
        try (var in = Device.class.getResourceAsStream("/assets/androidopt/soc_profiles.json")) {
            var reader = new InputStreamReader(in, StandardCharsets.UTF_8);
            for (JsonElement entry : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("profiles")) {
                JsonObject profile = entry.getAsJsonObject();
                for (JsonElement keyword : profile.getAsJsonArray("keywords")) {
                    if (id.contains(keyword.getAsString())) return toSoc(profile);
                }
            }
        } catch (Exception e) {
            AndroidOptMod.LOGGER.warn("SoC database unreadable: {}", e.toString());
        }
        return GENERIC;
    }

    private static Soc toSoc(JsonObject profile) {
        JsonObject rec = profile.getAsJsonObject("recommended");
        return new Soc(profile.get("name").getAsString(),
            rec.get("render_distance").getAsInt(), rec.get("gc_threshold_percent").getAsInt());
    }

    private static String prop(String name) {
        try {
            Process p = new ProcessBuilder("getprop", name).redirectErrorStream(true).start();
            try (var r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line = r.readLine();
                return line == null ? "" : line;
            }
        } catch (Exception e) {
            return "";
        }
    }

    private static String cpuInfo() {
        try {
            return Files.readString(Path.of("/proc/cpuinfo"));
        } catch (Exception e) {
            return "";
        }
    }
}
