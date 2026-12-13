package fr.eaielectronic.androidopt.memory;

import net.minecraft.resources.ResourceLocation;

import java.lang.ref.WeakReference;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ResourceLocationPool {
    public static final ResourceLocationPool INSTANCE = new ResourceLocationPool();

    private final ConcurrentHashMap<String, WeakReference<ResourceLocation>> pool;
    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);

    private long lastCleanup = 0;
    private static final long CLEANUP_INTERVAL_MS = 60_000;

    private ResourceLocationPool() {
        this.pool = new ConcurrentHashMap<>(4096);
    }

    public ResourceLocation intern(ResourceLocation rl) {
        if (rl == null) return null;

        String key = rl.getNamespace() + ":" + rl.getPath();

        WeakReference<ResourceLocation> ref = pool.get(key);
        if (ref != null) {
            ResourceLocation existing = ref.get();
            if (existing != null) {
                hits.incrementAndGet();
                return existing;
            }
        }

        pool.put(key, new WeakReference<>(rl));
        misses.incrementAndGet();

        long now = System.currentTimeMillis();
        if (now - lastCleanup > CLEANUP_INTERVAL_MS) {
            lastCleanup = now;
            cleanupExpired();
        }

        return rl;
    }

    private void cleanupExpired() {
        int removed = 0;
        var iterator = pool.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (entry.getValue().get() == null) {
                iterator.remove();
                removed++;
            }
        }
        if (removed > 0) {
            org.slf4j.LoggerFactory.getLogger("AndroidOpt")
                .debug("[RL Pool] Cleaned {} expired entries, {} remaining", removed, pool.size());
        }
    }

    public String getStats() {
        long h = hits.get();
        long m = misses.get();
        long total = h + m;
        float hitRate = total > 0 ? (h * 100.0f / total) : 0;
        return String.format("RL Pool: %d entries, %d hits, %d misses (%.1f%% hit rate)",
                pool.size(), h, m, hitRate);
    }

    public int size() {
        return pool.size();
    }

    public long estimatedSavedBytes() {
        return hits.get() * 40L;
    }
}
