package fr.eaielectronic.androidopt.client;

import com.google.gson.Gson;
import fr.eaielectronic.androidopt.AndroidOptMod;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.Resource;

public final class LazyGroups extends HashMap<String, Object> {
    private final Map<String, Resource> index = new HashMap<>();
    private final Gson gson;
    private final Class<?> type;
    private int loaded;

    public LazyGroups(Gson gson, Class<?> type) {
        this.gson = gson;
        this.type = type;
    }

    public void index(String key, Resource res) {
        index.put(key, res);
    }

    public int indexed() {
        return index.size();
    }

    @Override
    public synchronized Object get(Object key) {
        Object v = super.get(key);
        if (v != null || !(key instanceof String k)) return v;
        Resource res = index.remove(k);
        if (res == null) return null;
        try (Reader r = new InputStreamReader(res.open(), StandardCharsets.UTF_8)) {
            v = gson.fromJson(r, type);
            name(v);
            super.put(k, v);
            loaded++;
            return v;
        } catch (Exception e) {
            AndroidOptMod.LOGGER.warn("Lazy animation {} failed: {}", k, e.toString());
            return null;
        }
    }

    @Override
    public boolean containsKey(Object key) {
        return super.containsKey(key) || index.containsKey(key);
    }

    @Override
    public void clear() {
        super.clear();
        index.clear();
    }

    public int loaded() {
        return loaded;
    }

    private static void name(Object group) throws Exception {
        Map<?, ?> anims = (Map<?, ?>) group.getClass().getMethod("getAnimations").invoke(group);
        Method set = null;
        for (Map.Entry<?, ?> e : anims.entrySet()) {
            if (set == null) set = e.getValue().getClass().getMethod("setName", String.class);
            set.invoke(e.getValue(), e.getKey());
        }
    }
}
