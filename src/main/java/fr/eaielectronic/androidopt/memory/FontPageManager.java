package fr.eaielectronic.androidopt.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FontPageManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("AndroidOpt");
    public static final FontPageManager INSTANCE = new FontPageManager();

    private final LinkedHashMap<Integer, Boolean> loadedPages =
        new LinkedHashMap<>(32, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, Boolean> eldest) {
                if (size() > 32) {
                    LOGGER.debug("[Font Page Manager] Evicting font page {}", eldest.getKey());
                    return true;
                }
                return false;
            }
        };

    private int hits = 0;
    private int misses = 0;

    private FontPageManager() {}

    public boolean isPageLoaded(int codepoint) {
        int page = codepoint / 256;
        if (page == 0) return true;
        return loadedPages.containsKey(page);
    }

    public void loadPage(int codepoint) {
        int page = codepoint / 256;
        if (page == 0) return;

        if (!loadedPages.containsKey(page)) {
            misses++;
            loadedPages.put(page, Boolean.TRUE);
            LOGGER.debug("[Font Page Manager] Loaded font page {}", page);
        } else {
            hits++;
            loadedPages.put(page, Boolean.TRUE);
        }
    }

    public String getStats() {
        return String.format("Font Cache: %d pages, %d hits, %d misses", loadedPages.size(), hits, misses);
    }
}
