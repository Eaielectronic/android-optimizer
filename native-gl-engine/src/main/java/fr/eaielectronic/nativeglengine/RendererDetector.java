package fr.eaielectronic.nativeglengine;

public final class RendererDetector {
    public enum Renderer {
        MOBILEGLUES("MobileGlues"),
        GL4ES("GL4ES/HolyGL4ES"),
        ZINK("Zink (Mesa Vulkan)"),
        ANGLE("ANGLE (Google)"),
        LWJGL_DESKTOP("LWJGL Desktop"),
        UNKNOWN("Unknown");

        public final String displayName;
        Renderer(String displayName) { this.displayName = displayName; }
    }

    private static Renderer cached = null;

    private RendererDetector() {}

    public static Renderer detect() {
        if (cached != null) return cached;

        try {
            String vendor = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VENDOR);
            String renderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
            String version = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VERSION);

            NativeGLEngineMod.LOGGER.info("[NativeGLEngine] GL Vendor={}, Renderer={}, Version={}",
                vendor, renderer, version);

            if (vendor == null || renderer == null) {
                cached = Renderer.UNKNOWN;
                return cached;
            }

            String versionSafe = (version != null) ? version : "";
            if (renderer.contains("MobileGlues") || versionSafe.contains("MobileGlues")) {
                cached = Renderer.MOBILEGLUES;
            } else if (renderer.contains("Zink") || renderer.contains("zink")) {
                cached = Renderer.ZINK;
            } else if (vendor.contains("Google") || renderer.contains("ANGLE")) {
                cached = Renderer.ANGLE;
            } else if (renderer.contains("GL4ES") || renderer.contains("gl4es") ||
                       renderer.contains("HolyGL4ES")) {
                cached = Renderer.GL4ES;
            } else if (vendor.contains("NVIDIA") || vendor.contains("AMD") ||
                       vendor.contains("Intel")) {
                cached = Renderer.LWJGL_DESKTOP;
            } else {
                cached = Renderer.UNKNOWN;
            }
        } catch (Throwable e) {
            NativeGLEngineMod.LOGGER.debug("[NativeGLEngine] GL context non disponible encore : {}", e.getMessage());
            cached = Renderer.UNKNOWN;
        }

        return cached;
    }

    public static void reset() {
        cached = null;
    }

    public static Renderer getCurrent() {
        return cached != null ? cached : Renderer.UNKNOWN;
    }

    public static boolean isAndroidRenderer() {
        Renderer r = getCurrent();
        return r == Renderer.MOBILEGLUES || r == Renderer.GL4ES ||
               r == Renderer.ZINK || r == Renderer.ANGLE;
    }
}
