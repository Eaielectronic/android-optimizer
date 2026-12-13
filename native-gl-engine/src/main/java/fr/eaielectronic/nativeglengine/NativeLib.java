package fr.eaielectronic.nativeglengine;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class NativeLib {
    private static boolean loaded = false;
    private static boolean attemptedLoad = false;
    private static String loadError = null;

    private static final String LIB_NAME = "NativeGLEngine";
    private static final String LIB_RESOURCE_PATH = "/assets/nativeglengine/native/arm64-v8a/lib" + LIB_NAME + ".so";
    private static final String BHOOK_RESOURCE_PATH = "/assets/nativeglengine/native/arm64-v8a/libbytehook.so";

    private NativeLib() {}

    public static synchronized void tryLoad() {
        if (attemptedLoad) return;
        attemptedLoad = true;

        String osArch = System.getProperty("os.arch", "");
        String osName = System.getProperty("os.name", "").toLowerCase();
        boolean isAndroidArm64 = osArch.contains("aarch64") || osArch.contains("arm64");

        if (!isAndroidArm64) {
            loadError = "Architecture non ARM64 (" + osArch + "/" + osName + "), skip chargement natif";
            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] {}", loadError);
            return;
        }

        try {
            Path tempDir = Files.createTempDirectory("nativeglengine");
            Path bhookFile = tempDir.resolve("libbytehook.so");
            Path libFile = tempDir.resolve("lib" + LIB_NAME + ".so");

            try (InputStream is = NativeLib.class.getResourceAsStream(BHOOK_RESOURCE_PATH)) {
                if (is != null) {
                    Files.copy(is, bhookFile, StandardCopyOption.REPLACE_EXISTING);
                    System.load(bhookFile.toAbsolutePath().toString());
                    bhookFile.toFile().deleteOnExit();
                } else {
                    NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] libbytehook.so non trouvée dans le JAR (optionnelle si déjà chargée)");
                }
            }

            try (InputStream is = NativeLib.class.getResourceAsStream(LIB_RESOURCE_PATH)) {
                if (is == null) {
                    loadError = "Bibliothèque native non trouvée dans le JAR : " + LIB_RESOURCE_PATH;
                    NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] {}", loadError);
                    return;
                }
                Files.copy(is, libFile, StandardCopyOption.REPLACE_EXISTING);
            }

            System.load(libFile.toAbsolutePath().toString());
            loaded = true;
            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Bibliothèque native chargée avec succès");

            libFile.toFile().deleteOnExit();
            tempDir.toFile().deleteOnExit();
        } catch (UnsatisfiedLinkError e) {
            loadError = "UnsatisfiedLinkError : " + e.getMessage();
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Chargement natif échoué : {}", loadError);
        } catch (IOException e) {
            loadError = "IOException extraction .so : " + e.getMessage();
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Extraction .so échouée : {}", loadError);
        } catch (SecurityException e) {
            loadError = "SecurityException : " + e.getMessage();
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Permissions insuffisantes : {}", loadError);
        }
    }

    public static boolean isLoaded() { return loaded; }

    public static String getLoadError() { return loadError; }

    public static native int nativeSpawnParticle(
        float x, float y, float z,
        float vx, float vy, float vz,
        float maxAge, int texIndex,
        int r, int g, int b, int a);

    public static native int nativeTickParticles(float deltaTime);

    public static native void nativeClearParticles();

    public static native int nativeGetActiveParticleCount();

    public static native long nativeGetTotalParticlesSpawned();

    public static native int nativeGetThermalLevel();

    public static native int nativeGetCpuTemperature();

    public static native long nativePurgeNativeMemory();

    public static native long nativeGetSystemAvailableMemoryMB();

    public static native int nativeLz4CompressHC(
        java.nio.ByteBuffer srcBuf, int srcLen,
        java.nio.ByteBuffer dstBuf, int level);

    public static native int nativeLz4CompressFast(
        java.nio.ByteBuffer srcBuf, int srcLen,
        java.nio.ByteBuffer dstBuf, int acceleration);

    public static native int nativeLz4Decompress(
        java.nio.ByteBuffer srcBuf, int srcLen,
        java.nio.ByteBuffer dstBuf, int maxDecompressed);

    public static native int nativeLz4CompressBound(int srcLen);

    public static native int nativeBoostCurrentThread();

    public static native int nativeGetPCoreCount();
}
