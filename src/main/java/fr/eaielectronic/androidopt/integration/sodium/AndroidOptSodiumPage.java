package fr.eaielectronic.androidopt.integration.sodium;

import fr.eaielectronic.androidopt.OptConfig;
import org.embeddedt.embeddium.api.options.structure.OptionImpl;
import org.embeddedt.embeddium.api.options.structure.OptionGroup;
import org.embeddedt.embeddium.api.options.structure.OptionPage;
import org.embeddedt.embeddium.api.options.control.TickBoxControl;
import org.embeddedt.embeddium.api.options.control.SliderControl;
import org.embeddedt.embeddium.api.options.control.ControlValueFormatter;
import org.embeddedt.embeddium.api.options.structure.OptionStorage;
import org.embeddedt.embeddium.api.options.OptionIdentifier;
import org.embeddedt.embeddium.api.options.structure.OptionImpact;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

public class AndroidOptSodiumPage {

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

        // --- NATIVE GL ENGINE GROUP (CONDITIONNEL) ---
        if (ModList.get().isLoaded("nativeglengine")) {
            OptionGroup.Builder nativeGlGroup = OptionGroup.createBuilder();

            nativeGlGroup.add(OptionImpl.createBuilder(Integer.class, AndroidOptStorage.INSTANCE)
                .setName(Component.literal("GPU Budget (%)"))
                .setTooltip(Component.literal("Share of unified memory the native engine may use for GPU resources (%)."))
                .setControl(option -> new SliderControl(option, 10, 100, 5, ControlValueFormatter.percentage()))
                .setBinding(
                    (opts, value) -> OptConfig.NATIVE_GL_GPU_BUDGET_PERCENT.set(value),
                    (opts) -> OptConfig.NATIVE_GL_GPU_BUDGET_PERCENT.get()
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
                .setImpact(OptionImpact.HIGH)
                .build()
            );

            nativeGlGroup.add(OptionImpl.createBuilder(Boolean.class, AndroidOptStorage.INSTANCE)
                .setName(Component.literal("Vertex Quantizer"))
                .setTooltip(Component.literal("Stores vertices in a compact format using native SIMD code to save memory."))
                .setControl(TickBoxControl::new)
                .setBinding(
                    (opts, value) -> OptConfig.NATIVE_GL_VERTEX_QUANT.set(value),
                    (opts) -> OptConfig.NATIVE_GL_VERTEX_QUANT.get()
                )
                .setImpact(OptionImpact.MEDIUM)
                .build()
            );

            groups.add(nativeGlGroup.build());
        }

        return new OptionPage(OptionIdentifier.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("androidopt", "settings")), Component.literal("Android Opt"), com.google.common.collect.ImmutableList.copyOf(groups));
    }
}
