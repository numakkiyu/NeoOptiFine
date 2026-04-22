package com.neooptifine.fabric.ui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class ClassicSliderButton<T> extends AbstractSliderButton implements ClassicTooltipAccessor {
    private final ClassicOptionSpec<T> spec;
    private final List<Component> tooltipLines;
    private double neooptifine$lastAppliedSliderValue = Double.NaN;

    ClassicSliderButton(int x, int y, int width, int height, ClassicOptionSpec<T> spec) {
        super(x, y, width, height, Component.empty(), spec.sliderAdapter().toSliderValue(spec.read()));
        this.spec = spec;
        this.tooltipLines = spec.tooltipLines();
        this.active = spec.isInteractive();
        this.neooptifine$lastAppliedSliderValue = this.value;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(ClassicOptionValueFormatter.formatOptionValue(
            spec.controller().labelKey(),
            spec.valueFormatter().apply(spec.read())
        ));
    }

    @Override
    protected void applyValue() {
        if (!spec.isInteractive()) {
            return;
        }

        spec.write(spec.sliderAdapter().fromSliderValue(value));
        value = spec.sliderAdapter().toSliderValue(spec.read());
        neooptifine$lastAppliedSliderValue = value;
        updateMessage();
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.active = spec.isInteractive();
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(mouseX, mouseY);
        neooptifine$applyLiveValue();
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        super.onDrag(mouseX, mouseY, dragX, dragY);
        neooptifine$applyLiveValue();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
        if (handled) {
            neooptifine$applyLiveValue();
        }
        return handled;
    }

    private void neooptifine$applyLiveValue() {
        if (!spec.isInteractive()) {
            return;
        }

        if (Double.compare(neooptifine$lastAppliedSliderValue, this.value) == 0) {
            return;
        }

        applyValue();
    }

    @Override
    public List<Component> neooptifine$tooltipLines() {
        return tooltipLines;
    }
}
