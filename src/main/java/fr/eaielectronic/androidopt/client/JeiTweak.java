package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

public final class JeiTweak {
    private static final String KEY = "tooltipSearchMode";

    private JeiTweak() {}

    public static void apply() {
        if (!Config.active() || !Config.JEI_LIGHT_SEARCH.get() || !ModList.get().isLoaded("jei")) return;
        Path dir = FMLPaths.CONFIGDIR.get().resolve("jei");
        for (Path p : List.of(dir.resolve("client/default/jei-client.ini"), dir.resolve("jei-client.ini"))) {
            try {
                if (!Files.isRegularFile(p)) continue;
                String s = Files.readString(p);
                String t = s.replaceAll("(?m)^(\\s*" + KEY + "\\s*=\\s*)\\w+", "$1DISABLED");
                if (!t.equals(s)) {
                    Files.writeString(p, t);
                    AndroidOptMod.LOGGER.info("JEI tooltip search disabled");
                }
            } catch (Exception e) {
                AndroidOptMod.LOGGER.warn("JEI tweak failed: {}", e.toString());
            }
        }
    }
}
