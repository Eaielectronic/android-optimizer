package fr.eaielectronic.androidopt.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.OptConfig;
import net.minecraft.Util;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class UpdateChecker {

    private static final String JSON_URL =
        "https://raw.githubusercontent.com/Eaielectronic/android-optimizer/main/latest.json";
    private static final String DEFAULT_PAGE = "https://modrinth.com/mod/android-optimizer";

    private static volatile String latestVersion;
    private static volatile String pageUrl = DEFAULT_PAGE;
    private static volatile boolean dismissed;

    private UpdateChecker() {}

    public static void checkAsync() {
        if (!OptConfig.UPDATE_CHECK.get()) return;
        Thread t = new Thread(UpdateChecker::fetch, "AndroidOpt-UpdateCheck");
        t.setDaemon(true);
        t.start();
    }

    private static void fetch() {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest req = HttpRequest.newBuilder(URI.create(JSON_URL)).timeout(Duration.ofSeconds(8)).build();
            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) return;
            JsonObject json = JsonParser.parseString(res.body()).getAsJsonObject();
            String version = json.get("version").getAsString();
            if (json.has("url")) {
                String url = json.get("url").getAsString();
                if (url.startsWith("https://")) pageUrl = url;
            }
            String current = ModList.get().getModContainerById(AndroidOptMod.MODID)
                .map(c -> c.getModInfo().getVersion().toString()).orElse("0");
            if (isNewer(version, current) && !version.equals(OptConfig.IGNORED_VERSION.get())) {
                latestVersion = version;
            }
        } catch (Exception e) {
            AndroidOptMod.LOGGER.debug("[AndroidOpt] Update check failed: {}", e.toString());
        }
    }

    static boolean isNewer(String candidate, String current) {
        String[] a = candidate.split("[^0-9]+");
        String[] b = current.split("[^0-9]+");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? parse(a[i]) : 0;
            int y = i < b.length ? parse(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int parse(String s) {
        try { return s.isEmpty() ? 0 : Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }

    @SubscribeEvent
    public static void onTitleInit(ScreenEvent.Init.Post e) {
        String version = latestVersion;
        if (version == null || dismissed || !(e.getScreen() instanceof TitleScreen screen)) return;

        int w = 100, h = 20, x = screen.width / 2 - 154, y = 24;
        Button[] buttons = new Button[3];
        Runnable hide = () -> {
            dismissed = true;
            for (Button b : buttons) e.removeListener(b);
        };
        buttons[0] = Button.builder(Component.translatable("androidopt.update.open"),
            b -> Util.getPlatform().openUri(pageUrl)).bounds(x, y, w, h).build();
        buttons[1] = Button.builder(Component.translatable("androidopt.update.later"),
            b -> hide.run()).bounds(x + w + 4, y, w, h).build();
        buttons[2] = Button.builder(Component.translatable("androidopt.update.never"), b -> {
            OptConfig.IGNORED_VERSION.set(version);
            hide.run();
        }).bounds(x + 2 * (w + 4), y, w, h).build();
        for (Button b : buttons) e.addListener(b);
    }

    @SubscribeEvent
    public static void onTitleRender(ScreenEvent.Render.Post e) {
        String version = latestVersion;
        if (version == null || dismissed || !(e.getScreen() instanceof TitleScreen screen)) return;
        e.getGuiGraphics().drawCenteredString(screen.getMinecraft().font,
            Component.translatable("androidopt.update.available", version), screen.width / 2, 10, 0xFFFF55);
    }
}
