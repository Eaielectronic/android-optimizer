package fr.eaielectronic.androidopt.client.ui;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

sealed interface Row {
    String key();

    default int height() {
        return 34;
    }

    record Section(String key) implements Row {
        @Override
        public int height() {
            return 22;
        }
    }

    record Toggle(String key, ModConfigSpec.BooleanValue cfg) implements Row {}

    record Slider(String key, ModConfigSpec.IntValue cfg, int min, int max, boolean zeroIsAuto) implements Row {}

    record Choice(String key, ModConfigSpec.ConfigValue<String> cfg, List<String> ids,
                  Function<String, String> label) implements Row {}

    record Info(String key, Supplier<String> text) implements Row {
        @Override
        public int height() {
            return 24;
        }
    }
}
