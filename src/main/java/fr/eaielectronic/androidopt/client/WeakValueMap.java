package fr.eaielectronic.androidopt.client;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

public final class WeakValueMap<K, V> extends HashMap<K, V> {
    private final HashMap<K, WeakReference<V>> refs = new HashMap<>();
    private final ThreadLocal<Object> pinned = new ThreadLocal<>();

    public WeakValueMap(Map<K, V> from) {
        from.forEach(this::put);
    }

    @Override
    public synchronized V get(Object key) {
        WeakReference<V> r = refs.get(key);
        V v = r == null ? null : r.get();
        if (r != null && v == null) refs.remove(key);
        return v;
    }

    @Override
    public synchronized boolean containsKey(Object key) {
        V v = get(key);
        pinned.set(v);
        return v != null;
    }

    @Override
    public synchronized V put(K key, V value) {
        WeakReference<V> old = refs.put(key, new WeakReference<>(value));
        return old == null ? null : old.get();
    }

    @Override
    public synchronized V remove(Object key) {
        WeakReference<V> old = refs.remove(key);
        return old == null ? null : old.get();
    }

    @Override
    public synchronized int size() {
        refs.values().removeIf(r -> r.get() == null);
        return refs.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }
}
