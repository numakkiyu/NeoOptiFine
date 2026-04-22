package com.neooptifine.fabric.ui;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

final class ClassicOptionWidgets {
    private ClassicOptionWidgets() {
    }

    static <T> AbstractWidget createOptionWidget(int x, int y, int width, int height, ClassicOptionSpec<T> spec) {
        if (spec.isSlider()) {
            return new ClassicSliderButton<>(x, y, width, height, spec);
        }

        return new ClassicCycleButton<>(x, y, width, height, spec);
    }

    static <T> Component buildMessage(ClassicOptionSpec<T> spec) {
        return ClassicOptionValueFormatter.formatOptionValue(
            spec.controller().labelKey(),
            spec.valueFormatter().apply(spec.read())
        );
    }
}
