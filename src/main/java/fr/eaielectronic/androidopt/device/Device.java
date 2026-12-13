package fr.eaielectronic.androidopt.device;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Device {
    public static final boolean IS_ANDROID = detectAndroid();

    private static List<Chip> chips;
    private static Chip detected;

    private Device() {}

    public static synchronized List<Chip> chips() {
        if (chips == null) chips = loadChips();
        return chips;
    }

    public static synchronized Chip detected() {
        if (detected == null) detected = IS_ANDROID ? detect() : Chip.GENERIC;
        return detected;
    }

    public static Chip chip() {
        String id = Config.CHIP_ID.get();
        return id.isEmpty() ? detected() : chips().stream().filter(c -> c.id().equals(id)).findFirst().orElse(detected());
    }

    private static boolean detectAndroid() {
        String info = (System.getProperty("os.version", "") + System.getProperty("java.vendor", "")
            + System.getProperty("java.vm.name", "")).toLowerCase();
        return info.contains("android") || info.contains("dalvik");
    }

    private static Chip detect() {
        String signature = (prop("ro.soc.model") + " " + prop("ro.hardware") + " " + prop("ro.board.platform")
            + " " + cpuInfo()).toLowerCase();
        for (Chip chip : chips()) {
            if (chip.keywords().stream().anyMatch(signature::contains)) return chip;
        }
        return Chip.GENERIC;
    }

    private static List<Chip> loadChips() {
        List<Chip> list = new ArrayList<>();
        try (var in = Device.class.getResourceAsStream("/assets/androidopt/soc_profiles.json")) {
            var reader = new InputStreamReader(in, StandardCharsets.UTF_8);
            for (JsonElement entry : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("profiles")) {
                list.add(toChip(entry.getAsJsonObject()));
            }
        } catch (Exception e) {
            AndroidOptMod.LOGGER.warn("Chip database unreadable: {}", e.toString());
        }
        return list;
    }

    private static Chip toChip(JsonObject profile) {
        List<String> keywords = new ArrayList<>();
        profile.getAsJsonArray("keywords").forEach(k -> keywords.add(k.getAsString()));
        return new Chip(profile.get("id").getAsString(), profile.get("name").getAsString(), keywords,
            profile.getAsJsonObject("recommended").get("render_distance").getAsInt(),
            profile.has("big_cores_mask") ? profile.get("big_cores_mask").getAsString() : "f0");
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
