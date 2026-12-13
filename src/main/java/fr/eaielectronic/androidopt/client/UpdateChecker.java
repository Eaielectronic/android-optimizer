package fr.eaielectronic.androidopt.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.Util;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class UpdateChecker {
    private static final String JSON_URL =
        "https://raw.githubusercontent.com/Eaielectronic/android-optimizer/main/latest.json";
    private static final String DEFAULT_PAGE = "https://modrinth.com/mod/android-optimizer";

    private static volatile String newVersion;
    private static volatile String page = DEFAULT_PAGE;
    private static boolean dismissed;

    private UpdateChecker() {}

    static void start() {
        if (Config.UPDATE_CHECK.get()) CompletableFuture.runAsync(UpdateChecker::fetch);
    }

    private static void fetch() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(JSON_URL)).timeout(Duration.ofSeconds(8)).build();
            HttpResponse<String> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build().send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return;
            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            String version = json.get("version").getAsString();
            if (json.has("url") && json.get("url").getAsString().startsWith("https://")) {
                page = json.get("url").getAsString();
            }
            if (isNewer(version, installedVersion()) && !version.equals(Config.IGNORED_VERSION.get())) {
                newVersion = version;
            }
        } catch (Exception e) {
            AndroidOptMod.LOGGER.debug("Update check failed: {}", e.toString());
        }
    }

    private static String installedVersion() {
        return ModList.get().getModContainerById(AndroidOptMod.MODID)
            .map(c -> c.getModInfo().getVersion().toString()).orElse("0");
    }

    static boolean isNewer(String candidate, String current) {
        String[] a = candidate.split("[^0-9]+");
        String[] b = current.split("[^0-9]+");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = number(a, i), y = number(b, i);
            if (x != y) return x > y;
        }
        return false;
    }

    private static int number(String[] parts, int i) {
        try {
            return i < parts.length ? Integer.parseInt(parts[i]) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static boolean visible(Object screen) {
        return newVersion != null && !dismissed && screen instanceof TitleScreen;
    }

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!visible(event.getScreen())) return;
        String version = newVersion;
        int width = 100, x = event.getScreen().width / 2 - 154;
        Button[] buttons = new Button[3];
        Runnable hide = () -> {
            dismissed = true;
            for (Button b : buttons) event.removeListener(b);
        };
        buttons[0] = button("open", x, width, b -> Util.getPlatform().openUri(page));
        buttons[1] = button("later", x + width + 4, width, b -> hide.run());
        buttons[2] = button("never", x + 2 * (width + 4), width, b -> {
            Config.IGNORED_VERSION.set(version);
            Config.SPEC.save();
            hide.run();
        });
        for (Button b : buttons) event.addListener(b);
    }

    private static Button button(String key, int x, int width, Button.OnPress action) {
        return Button.builder(Component.translatable("androidopt.update." + key), action)
            .bounds(x, 24, width, 20).build();
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (!visible(event.getScreen())) return;
        event.getGuiGraphics().drawCenteredString(event.getScreen().getMinecraft().font,
            Component.translatable("androidopt.update.available", newVersion),
            event.getScreen().width / 2, 10, 0xFFFF55);
    }
}
