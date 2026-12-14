package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import java.lang.reflect.Field;
import java.nio.file.spi.FileSystemProvider;
import java.util.Map;
import sun.misc.Unsafe;

public final class FsRegistryTrim {
    private FsRegistryTrim() {}

    public static void apply() {
        int done = 0;
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            Unsafe u = (Unsafe) f.get(null);
            for (FileSystemProvider p : FileSystemProvider.installedProviders()) {
                done += swap(u, p, p.getClass());
            }
            Class<?> jc = Class.forName("cpw.mods.jarhandling.impl.JarContentsImpl", false, FileSystemProvider.class.getClassLoader() == null ? FsRegistryTrim.class.getClassLoader() : FileSystemProvider.class.getClassLoader());
            Field uf = jc.getDeclaredField("UFSP");
            Object ufsp = u.getObject(u.staticFieldBase(uf), u.staticFieldOffset(uf));
            if (ufsp != null) done += swap(u, ufsp, ufsp.getClass());
        } catch (Throwable t) {
            AndroidOptMod.LOGGER.warn("File system registry trim: {}", t.toString());
        }
        AndroidOptMod.LOGGER.info("Weakened {} file system registries", done);
    }

    @SuppressWarnings("unchecked")
    private static int swap(Unsafe u, Object owner, Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            String n = c.getName();
            if (!n.startsWith("cpw.mods.niofs") && !n.startsWith("net.neoforged.jarjar")) continue;
            try {
                Field f = c.getDeclaredField("fileSystems");
                long off = u.objectFieldOffset(f);
                Object cur = u.getObject(owner, off);
                if (cur instanceof WeakValueMap || !(cur instanceof Map)) return 0;
                Map<Object, Object> weak;
                synchronized (cur) {
                    weak = new WeakValueMap<>((Map<Object, Object>) cur);
                }
                u.putObjectVolatile(owner, off, weak);
                return 1;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return 0;
    }
}
