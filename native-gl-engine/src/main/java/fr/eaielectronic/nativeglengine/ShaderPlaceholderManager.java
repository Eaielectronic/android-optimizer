package fr.eaielectronic.nativeglengine;

public final class ShaderPlaceholderManager {
    private ShaderPlaceholderManager() {}

    public static String getMagentaFragmentShader() {
        return "#version 150\n" +
               "out vec4 fragColor;\n" +
               "void main() {\n" +
               "    fragColor = vec4(1.0, 0.0, 1.0, 1.0);\n" +
               "}\n";
    }

    public static String getPassthroughVertexShader() {
        return "#version 150\n" +
               "in vec3 Position;\n" +
               "uniform mat4 ModelViewMat;\n" +
               "uniform mat4 ProjMat;\n" +
               "void main() {\n" +
               "    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n" +
               "}\n";
    }
}
