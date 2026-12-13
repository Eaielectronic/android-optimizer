package fr.eaielectronic.nativeglengine;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;

public final class ShaderCompilerBridge {
    private static final ExecutorService COMPILER_POOL = Executors.newFixedThreadPool(2, new ThreadFactory() {
        private int count = 0;
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "NativeGLEngine-ShaderCompiler-" + (count++));
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            return t;
        }
    });

    private ShaderCompilerBridge() {}

    private static native byte[] nativeCompileGLSLtoSPIRV(String glslSource, int shaderType, int socVendor);

    private static native String nativeConvertSPIRVtoESSL(byte[] spirvBytes);

    private static native String nativeGetDriverVersion();

    public static byte[] compileGLSLtoSPIRV(String glslSource, int shaderType) {
        if (!NativeLib.isLoaded()) return null;

        try {
            int socVendor = AndroidOptBridge.getSocVendor().ordinal();
            return nativeCompileGLSLtoSPIRV(glslSource, shaderType, socVendor);
        } catch (UnsatisfiedLinkError e) {
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] JNI compileGLSLtoSPIRV non disponible");
            return null;
        } catch (RuntimeException e) {
            NativeGLEngineMod.LOGGER.error("[NativeGLEngine] Shaderc compilation ERROR: {}", e.getMessage());
            return null;
        }
    }

    public static String convertSPIRVtoESSL(byte[] spirvBytes) {
        if (!NativeLib.isLoaded() || spirvBytes == null) return null;

        try {
            return nativeConvertSPIRVtoESSL(spirvBytes);
        } catch (UnsatisfiedLinkError e) {
            NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] JNI convertSPIRVtoESSL non disponible");
            return null;
        }
    }

    public static String getDriverVersion() {
        if (!NativeLib.isLoaded()) return "unknown";

        try {
            String version = nativeGetDriverVersion();
            return version != null ? version : "unknown";
        } catch (UnsatisfiedLinkError e) {
            return "unknown";
        }
    }

    public static void compileAsync(String glslSource, int shaderType, String hash,
                                     Consumer<byte[]> onComplete) {
        COMPILER_POOL.submit(() -> {
            try {
                NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Starting async compile for shader {}", hash.substring(0, 8));
                byte[] spirv = compileGLSLtoSPIRV(glslSource, shaderType);
                if (spirv != null) {
                    NativeGLEngineMod.LOGGER.info("[NativeGLEngine] Async compile SUCCESS for shader {}", hash.substring(0, 8));
                    ShaderCacheManager.saveSpirvToDisk(hash, spirv);
                } else {
                    NativeGLEngineMod.LOGGER.warn("[NativeGLEngine] Async compile FAILED (native STUB returned null?) for shader {}", hash.substring(0, 8));
                }
                onComplete.accept(spirv);
            } catch (Exception e) {
                NativeGLEngineMod.LOGGER.error("[NativeGLEngine] Compilation async exception: {}", e.getMessage(), e);
                onComplete.accept(null);
            }
        });
    }
}
