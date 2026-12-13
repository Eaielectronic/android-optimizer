package fr.eaielectronic.nativeglengine;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ConcurrentHashMap;

public final class ShaderCacheManager {
    private static final ConcurrentHashMap<String, Integer> memoryCache = new ConcurrentHashMap<>();

    private static Path cacheDir;
    private static boolean initialized = false;

    private ShaderCacheManager() {}

    public static synchronized void init() {
        if (initialized) return;
        initialized = true;

        try {
            Path gameDir = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get();
            cacheDir = gameDir.resolve("nativeglengine_shader_cache");

            java.nio.file.Files.createDirectories(cacheDir.resolve("vulkan"));
            java.nio.file.Files.createDirectories(cacheDir.resolve("gles"));

            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Cache shader initialisé : {}", cacheDir);
        } catch (java.io.IOException e) {
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Impossible de créer le cache shader : {}", e.getMessage());
            cacheDir = null;
        }
    }

    public static String computeHash(String glslSource, String socName, String driverVersion) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(glslSource.getBytes());
            digest.update(socName.getBytes());
            digest.update(driverVersion.getBytes());
            digest.update("mc1.21.1".getBytes());
            digest.update(("ngle" + NativeGLEngineMod.MOD_ID).getBytes());

            byte[] hash = digest.digest();
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public static Integer getFromMemoryCache(String hash) {
        return memoryCache.get(hash);
    }

    public static void putToMemoryCache(String hash, int shaderId) {
        memoryCache.put(hash, shaderId);
    }

    public static void trimMemoryCache() {
        int size = memoryCache.size();
        memoryCache.clear();
        NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Cache shader mémoire vidé ({} entrées)", size);
    }

    public static int getMemoryCacheSize() {
        return memoryCache.size();
    }

    public static Integer loadFromDisk(String hash) {
        if (cacheDir == null) return null;

        Path esslPath = cacheDir.resolve("gles").resolve(hash + ".essl");
        if (Files.exists(esslPath)) {
            try {
                String esslSource = Files.readString(esslPath);
                NativeGLEngineMod.LOGGER.debug("[NativeGLEngine] Cache disque HIT (ESSL) : {}", hash.substring(0, 16));
                return null;
            } catch (IOException e) {
                NativeGLEngineMod.LOGGER.debug("[NativeGLEngine] Erreur lecture cache disque : {}", e.getMessage());
            }
        }

        return null;
    }

    public static void saveToDisk(String hash, String esslSource) {
        if (cacheDir == null) {
            NativeGLEngineMod.LOGGER.error("[NativeGLEngine] saveToDisk failed: cacheDir is null!");
            return;
        }

        try {
            Path esslPath = cacheDir.resolve("gles").resolve(hash + ".essl");
            Files.writeString(esslPath, esslSource);
            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Cache disque WRITE OK (ESSL): {}", esslPath.toString());
        } catch (Exception e) {
            NativeGLEngineMod.LOGGER.error("[NativeGLEngine] Erreur écriture cache disque: {}", e.getMessage(), e);
        }
    }

    public static void saveSpirvToDisk(String hash, byte[] spirvBytes) {
        if (cacheDir == null) {
            NativeGLEngineMod.LOGGER.error("[NativeGLEngine] saveSpirvToDisk failed: cacheDir is null!");
            return;
        }

        try {
            Path spvPath = cacheDir.resolve("vulkan").resolve(hash + ".spv");
            Files.write(spvPath, spirvBytes);
            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] SPIR-V cache WRITE OK: {} ({} bytes)", spvPath.toString(), spirvBytes.length);
        } catch (Exception e) {
            NativeGLEngineMod.LOGGER.error("[NativeGLEngine] Erreur écriture SPIR-V: {}", e.getMessage(), e);
        }
    }

    public static byte[] loadSpirvFromDisk(String hash) {
        if (cacheDir == null) return null;

        Path spvPath = cacheDir.resolve("vulkan").resolve(hash + ".spv");
        if (Files.exists(spvPath)) {
            try {
                return Files.readAllBytes(spvPath);
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    public static int getDiskCacheSize() {
        if (cacheDir == null) return 0;
        int count = 0;
        try {
            for (String subdir : new String[]{"vulkan", "gles"}) {
                Path dir = cacheDir.resolve(subdir);
                if (Files.exists(dir)) {
                    try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                        for (Path entry : stream) {
                            if (!entry.getFileName().toString().endsWith(".meta.json")) {
                                count++;
                            }
                        }
                    }
                }
            }
        } catch (IOException ignored) {}
        return count;
    }

    public static void clearDiskCache() {
        if (cacheDir == null) return;
        try {
            for (String subdir : new String[]{"vulkan", "gles"}) {
                Path dir = cacheDir.resolve(subdir);
                if (Files.exists(dir)) {
                    try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                        for (Path entry : stream) {
                            Files.deleteIfExists(entry);
                        }
                    }
                }
            }
            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Cache disque shader vidé");
        } catch (IOException e) {
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Erreur vidage cache : {}", e.getMessage());
        }
    }
}
