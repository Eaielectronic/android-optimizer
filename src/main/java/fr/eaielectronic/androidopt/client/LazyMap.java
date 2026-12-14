package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class LazyMap<K, V> extends HashMap<K, V> {
    private final Map<Object, Supplier<V>> pending = new HashMap<>();

    public void later(K key, Supplier<V> loader) {
        pending.put(key, loader);
    }

    public int pending() {
        return pending.size();
    }

    @Override
    public synchronized V get(Object key) {
        V v = super.get(key);
        if (v != null) return v;
        Supplier<V> loader = pending.remove(key);
        if (loader == null) return null;
        try {
            v = loader.get();
        } catch (RuntimeException e) {
            AndroidOptMod.LOGGER.warn("Lazy load {} failed: {}", key, e.toString());
            return null;
        }
        if (v != null) super.put((K) key, v);
        return v;
    }

    @Override
    public boolean containsKey(Object key) {
        return super.containsKey(key) || pending.containsKey(key);
    }

    @Override
    public void clear() {
        super.clear();
        pending.clear();
    }
}
