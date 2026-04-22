package com.neooptifine.fabric.ui;

import com.neooptifine.mapping.ClassicOptionController;
import com.neooptifine.mapping.ConfigMapper;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.network.chat.Component;

record ClassicOptionSpec<T>(
    ConfigMapper mapper,
    ClassicOptionController<T> controller,
    Function<T, Component> valueFormatter,
    ClassicSliderAdapter<T> sliderAdapter,
    List<Component> tooltipLines
) {
    ClassicOptionSpec(ConfigMapper mapper, ClassicOptionController<T> controller, Function<T, Component> valueFormatter) {
        this(mapper, controller, valueFormatter, null, List.of());
    }

    ClassicOptionSpec {
        Objects.requireNonNull(mapper, "mapper");
        Objects.requireNonNull(controller, "controller");
        Objects.requireNonNull(valueFormatter, "valueFormatter");
        tooltipLines = List.copyOf(Objects.requireNonNull(tooltipLines, "tooltipLines"));
    }

    boolean isSlider() {
        return sliderAdapter != null;
    }

    T read() {
        return controller.read();
    }

    void write(T value) {
        mapper.write(controller.optionId(), value);
    }

    void cycle() {
        mapper.cycle(controller.optionId());
    }

    boolean isInteractive() {
        return controller.isInteractive();
    }
}
