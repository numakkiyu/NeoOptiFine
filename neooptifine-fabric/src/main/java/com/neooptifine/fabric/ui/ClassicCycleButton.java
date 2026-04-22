package com.neooptifine.fabric.ui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

final class ClassicCycleButton<T> extends Button implements ClassicTooltipAccessor {
    private final ClassicOptionSpec<T> spec;
    private final List<Component> tooltipLines;

    ClassicCycleButton(int x, int y, int width, int height, ClassicOptionSpec<T> spec) {
        super(x, y, width, height, ClassicOptionWidgets.buildMessage(spec), button -> {
            spec.cycle();
            button.setMessage(ClassicOptionWidgets.buildMessage(spec));
        }, DEFAULT_NARRATION);
        this.spec = spec;
        this.tooltipLines = spec.tooltipLines();
        this.active = spec.isInteractive();
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.active = spec.isInteractive();
        setMessage(ClassicOptionWidgets.buildMessage(spec));
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public List<Component> neooptifine$tooltipLines() {
        return tooltipLines;
    }
}
