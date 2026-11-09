package fr.eaielectronic.androidopt.integration.sodium;

import fr.eaielectronic.androidopt.OptConfig;
import net.caffeinemc.mods.sodium.client.gui.options.OptionImpl;
import net.caffeinemc.mods.sodium.client.gui.options.OptionGroup;
import net.caffeinemc.mods.sodium.client.gui.options.OptionPage;
import net.caffeinemc.mods.sodium.client.gui.options.control.TickBoxControl;
import net.caffeinemc.mods.sodium.client.gui.options.control.SliderControl;
import net.caffeinemc.mods.sodium.client.gui.options.control.ControlValueFormatter;
import net.caffeinemc.mods.sodium.client.gui.options.storage.OptionStorage;
import net.caffeinemc.mods.sodium.client.gui.options.OptionImpact;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class AndroidOptSodiumNativePage {

    public static class AndroidOptStorage implements OptionStorage<Object> {
        public static final AndroidOptStorage INSTANCE = new AndroidOptStorage();
        @Override public Object getData() { return this; }
        @Override public void save() { 
            OptConfig.SPEC.save();
        }
    }

    public static OptionPage createPage() {
        List<OptionGroup> groups = new ArrayList<>();
        
        // --- PERFORMANCE GROUP ---
        OptionGroup.Builder perfGroup = OptionGroup.createBuilder();
        
        perfGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Render Distance"))
            .setTooltip(Component.literal("Render distance forced at startup, in chunks. 0 keeps your own setting. Lower = more FPS."))
            .setControl(option -> new SliderControl(option, 0, 32, 1, ControlValueFormatter.number()))
            .setBinding(
                (opts, value) -> OptConfig.RENDER_DISTANCE.set(value),
                (opts) -> OptConfig.RENDER_DISTANCE.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );
        
        perfGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("BER Cull Distance"))
            .setTooltip(Component.literal("Block entities (including Create machines) farther than this many blocks are hidden. Lower = more FPS, but machines stop animating sooner."))
            .setControl(option -> new SliderControl(option, 4, 64, 1, ControlValueFormatter.number()))
            .setBinding(
                (opts, value) -> OptConfig.BER_CULL_DISTANCE.set(value),
                (opts) -> OptConfig.BER_CULL_DISTANCE.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );

        perfGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Max RAM Budget (MB)"))
            .setTooltip(Component.literal("Total RAM the game may use, in MB, including about 250 MB of native overhead."))
            .setControl(option -> new SliderControl(option, 1500, 4096, 50, ControlValueFormatter.number()))
            .setBinding(
                (opts, value) -> OptConfig.MAX_TOTAL_RAM_MB.set(value),
                (opts) -> OptConfig.MAX_TOTAL_RAM_MB.get()
            )
            .build()
        );

        perfGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Off-Heap Arena (MB)"))
            .setTooltip(Component.literal("Size of the native memory arena in MB. Lower it if the game crashes at startup."))
            .setControl(option -> new SliderControl(option, 50, 500, 10, ControlValueFormatter.number()))
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_OFF_HEAP_SIZE_MB.set(value),
                (opts) -> OptConfig.NATIVE_GL_OFF_HEAP_SIZE_MB.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );

        perfGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("GC Threshold (%)"))
            .setTooltip(Component.literal("Memory use (%) at which caches are cleaned in the background. Lower = cleans more often with shorter pauses."))
            .setControl(option -> new SliderControl(option, 50, 95, 1, ControlValueFormatter.percentage()))
            .setBinding(
                (opts, value) -> OptConfig.GC_THRESHOLD_PERCENT.set(value),
                (opts) -> OptConfig.GC_THRESHOLD_PERCENT.get()
            )
            .build()
        );

        groups.add(perfGroup.build());

        // --- TOGGLES GROUP ---
        OptionGroup.Builder toggleGroup = OptionGroup.createBuilder();

        toggleGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Texture Downscale"))
            .setTooltip(Component.literal("Halves block and item textures larger than 16x16. Saves 150-300 MB of GPU memory but looks blurrier. Restart required."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.TEXTURE_DOWNSCALE_ENABLED.set(value),
                (opts) -> OptConfig.TEXTURE_DOWNSCALE_ENABLED.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );

        toggleGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Render Scale (75%)"))
            .setTooltip(Component.literal("Renders the world at 75% resolution then upscales it. +40-60% FPS but slightly blurry."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.RENDER_SCALE_ENABLED.set(value),
                (opts) -> OptConfig.RENDER_SCALE_ENABLED.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );

        toggleGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Sable UDP Fix"))
            .setTooltip(Component.literal("Disables Sable's experimental UDP handshake that can freeze the game for 200-300 ms."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.SABLE_UDP_FIX.set(value),
                (opts) -> OptConfig.SABLE_UDP_FIX.get()
            )
            .build()
        );

        toggleGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Lazy JEI Index"))
            .setTooltip(Component.literal("Builds the JEI item index in the background for a faster launch."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.LAZY_JEI_INDEX.set(value),
                (opts) -> OptConfig.LAZY_JEI_INDEX.get()
            )
            .build()
        );

        toggleGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Lazy Fonts"))
            .setTooltip(Component.literal("Loads Unicode font glyph pages only when they are first needed."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.LAZY_FONTS.set(value),
                (opts) -> OptConfig.LAZY_FONTS.get()
            )
            .build()
        );

        toggleGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("NBT Off-Heap"))
            .setTooltip(Component.literal("Compresses data of distant entities and stores it outside the Java heap to reduce garbage collection work."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NBT_OFFHEAP.set(value),
                (opts) -> OptConfig.NBT_OFFHEAP.get()
            )
            .build()
        );

        groups.add(toggleGroup.build());

        // --- NATIVE GL GROUP ---
        OptionGroup.Builder nativeGlGroup = OptionGroup.createBuilder();

        nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Off-Heap Arena"))
            .setTooltip(Component.literal("Uses a native memory arena for image and vertex buffers to ease pressure on the Java garbage collector."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_OFF_HEAP_ENABLED.set(value),
                (opts) -> OptConfig.NATIVE_GL_OFF_HEAP_ENABLED.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );

        nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Shader Compiler"))
            .setTooltip(Component.literal("Compiles shaders in the background using SPIR-V/Shaderc."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_SHADER_COMPILER.set(value),
                (opts) -> OptConfig.NATIVE_GL_SHADER_COMPILER.get()
            )
            .setImpact(OptionImpact.HIGH)
            .build()
        );

        nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("GL Interceptor"))
            .setTooltip(Component.literal("Intercepts low-level OpenGL calls (such as texture uploads) for optimization."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_GL_INTERCEPTOR.set(value),
                (opts) -> OptConfig.NATIVE_GL_GL_INTERCEPTOR.get()
            )
            .build()
        );

        nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Async Buffers"))
            .setTooltip(Component.literal("Sends chunk buffers to the GPU asynchronously."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_ASYNC_BUFFERS.set(value),
                (opts) -> OptConfig.NATIVE_GL_ASYNC_BUFFERS.get()
            )
            .build()
        );

        nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Hardware TexCompress"))
            .setTooltip(Component.literal("Compresses uploaded textures (ASTC/ETC2) in native code to save GPU memory."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_TEX_COMPRESS.set(value),
                (opts) -> OptConfig.NATIVE_GL_TEX_COMPRESS.get()
            )
            .build()
        );

        nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Vertex Quantizer"))
            .setTooltip(Component.literal("Stores vertices in a compact format to save memory."))
            .setControl(TickBoxControl::new)
            .setBinding(
                (opts, value) -> OptConfig.NATIVE_GL_VERTEX_QUANT.set(value),
                (opts) -> OptConfig.NATIVE_GL_VERTEX_QUANT.get()
            )
            .build()
        );

        groups.add(nativeGlGroup.build());

        // --- THERMAL GROUP ---
        OptionGroup.Builder thermalGroup = OptionGroup.createBuilder();

        thermalGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Warning Temp (°C)"))
            .setTooltip(Component.literal("Temperature (°C) at which the frame budget drops to REDUCED."))
            .setControl(option -> new SliderControl(option, 35, 99, 1, ControlValueFormatter.number()))
            .setBinding(
                (opts, value) -> OptConfig.THERMAL_WARNING_TEMP.set(value),
                (opts) -> OptConfig.THERMAL_WARNING_TEMP.get()
            )
            .build()
        );

        thermalGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
            .setName(Component.literal("Critical Temp (°C)"))
            .setTooltip(Component.literal("Temperature (°C) at which the frame budget drops to CRITICAL."))
            .setControl(option -> new SliderControl(option, 40, 99, 1, ControlValueFormatter.number()))
            .setBinding(
                (opts, value) -> OptConfig.THERMAL_CRITICAL_TEMP.set(value),
                (opts) -> OptConfig.THERMAL_CRITICAL_TEMP.get()
            )
            .build()
        );

        groups.add(thermalGroup.build());

        return new OptionPage(Component.literal("Android Opt"), com.google.common.collect.ImmutableList.copyOf(groups));
    }
}
