package fr.eaielectronic.nativeglengine;

import java.nio.IntBuffer;

public final class GLInterceptorBridge {
    private static boolean installed = false;

    private static long totalGLCalls = 0;
    private static long dedupedCalls = 0;
    private static long deferredTextures = 0;
    private static long subImageCount = 0;
    private static long asyncSubmitted = 0;
    private static long asyncUploaded = 0;

    private GLInterceptorBridge() {}

    private static native boolean nativeInstallHooks();
    private static native void nativeUninstallHooks();
    private static native long nativeGetTotalGLCalls();
    private static native long nativeGetDedupedCalls();
    private static native long nativeGetDeferredTextures();
    private static native void nativeDrainTextureQueue(int maxUploads);

    public static native boolean nativeSubmitAsyncCompress(
        int target, int level, int internalFormat,
        int width, int height, int border,
        int format, int type,
        IntBuffer pixels
    );

    public static native boolean nativeCompressAndUploadSync(
        int target, int level, int internalFormat,
        int width, int height, int border,
        int format, int type,
        IntBuffer pixels
    );

    public static native int nativeDrainCompressedQueue(int maxUploads, int maxTimeUs);

    public static native int nativeGetPendingCount();

    public static synchronized void install() {
        if (installed || !NativeLib.isLoaded()) return;

        try {
            installed = nativeInstallHooks();
            if (installed) {
                NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Hooks GL installés avec succès");
            } else {
                NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Installation des hooks GL échouée (handle LWJGL non trouvé ?)");
            }
        } catch (UnsatisfiedLinkError e) {
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] JNI hooks GL non disponible");
        }
    }

    public static synchronized void uninstall() {
        if (!installed) return;

        try {
            nativeUninstallHooks();
            installed = false;
            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Hooks GL désinstallés");
        } catch (UnsatisfiedLinkError ignored) {}
    }

    public static boolean submitAsyncCompress(
            int target, int level, int internalFormat,
            int width, int height, int border,
            int format, int type, IntBuffer pixels) {
        if (!NativeLib.isLoaded()) return false;
        try {
            boolean accepted = nativeSubmitAsyncCompress(
                target, level, internalFormat,
                width, height, border,
                format, type, pixels
            );
            if (accepted) {
                asyncSubmitted++;
            }
            return accepted;
        } catch (UnsatisfiedLinkError e) {
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] nativeSubmitAsyncCompress non disponible");
            return false;
        }
    }

    public static boolean compressAndUploadSync(
            int target, int level, int internalFormat,
            int width, int height, int border,
            int format, int type, IntBuffer pixels) {
        if (!NativeLib.isLoaded()) return false;
        try {
            boolean accepted = nativeCompressAndUploadSync(
                target, level, internalFormat,
                width, height, border,
                format, type, pixels
            );
            if (accepted) {
                asyncUploaded++;
            }
            return accepted;
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    public static void drainCompressedQueue(int maxUploads, int maxTimeUs) {
        if (!NativeLib.isLoaded()) return;
        try {
            int uploaded = nativeDrainCompressedQueue(maxUploads, maxTimeUs);
            asyncUploaded += uploaded;
        } catch (UnsatisfiedLinkError ignored) {}
    }

    public static void drainTextureQueue(int maxUploads) {
        if (!installed) return;
        try {
            nativeDrainTextureQueue(maxUploads);
        } catch (UnsatisfiedLinkError ignored) {}
    }

    public static void refreshStats() {
        if (!NativeLib.isLoaded()) return;
        try {
            if (installed) {
                totalGLCalls = nativeGetTotalGLCalls();
                dedupedCalls = nativeGetDedupedCalls();
                deferredTextures = nativeGetDeferredTextures();
            }
        } catch (UnsatisfiedLinkError ignored) {}
    }

    public static void incrementSubImageCount() {
        subImageCount++;
    }

    public static boolean isInstalled() { return installed; }
    public static long getTotalGLCalls() { return totalGLCalls; }
    public static long getDedupedCalls() { return dedupedCalls; }
    public static long getDeferredTextures() { return deferredTextures; }
    public static long getSubImageCount() { return subImageCount; }
    public static long getAsyncSubmitted() { return asyncSubmitted; }
    public static long getAsyncUploaded() { return asyncUploaded; }

    public static int getDedupPercent() {
        if (totalGLCalls == 0) return 0;
        return (int) ((dedupedCalls * 100) / totalGLCalls);
    }

    public static int getPendingCount() {
        if (!NativeLib.isLoaded()) return 0;
        try {
            return nativeGetPendingCount();
        } catch (UnsatisfiedLinkError e) {
            return 0;
        }
    }
}
