package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.compat.IrisCompat;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.ui.ClassicMenuId;
import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class MenuScreen extends OptionsSubScreen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COLUMN_GAP = 10;
    private static final int ROW_GAP = 21;

    private final ClassicMenuId menuId;
    private ClassicTooltipRenderer.PanelBounds tooltipUpperArea;
    private ClassicTooltipRenderer.PanelBounds tooltipLowerArea;

    public MenuScreen(Screen lastScreen, Options options, ClassicMenuId menuId) {
        super(lastScreen, options, Component.translatable(menuId.titleKey()));
        this.menuId = menuId;
    }

    @Override
    protected void init() {
        int leftX = width / 2 - BUTTON_WIDTH - (COLUMN_GAP / 2);
        int rightX = width / 2 + (COLUMN_GAP / 2);
        int baseY = height / 6 - 6;
        int nextFreeRow;
        ClassicOptionCatalog catalog = NeoOptiFineClientState.optionCatalog(options);

        if (menuId == ClassicMenuId.SHADERS) {
            nextFreeRow = initShadersMenu(catalog, leftX, rightX, baseY);
        } else {
            List<ClassicOptionSpec<?>> specs = catalog.menuOptions(menuId);
            for (int index = 0; index < specs.size(); index++) {
                int x = (index % 2 == 0) ? leftX : rightX;
                int y = rowY(baseY, index / 2);
                addOptionButton(x, y, specs.get(index));
            }
            nextFreeRow = (specs.size() + 1) / 2;
        }

        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - 200) / 2, rowY(baseY, nextFreeRow) + 12, 200, BUTTON_HEIGHT)
                .build()
        );

        int splitRow = Math.max(1, nextFreeRow - 2);
        tooltipUpperArea = ClassicTooltipRenderer.panelBounds(
            leftX,
            baseY - 12,
            rightX + BUTTON_WIDTH,
            rowY(baseY, splitRow) - 4
        );
        tooltipLowerArea = ClassicTooltipRenderer.panelBounds(
            leftX,
            rowY(baseY, splitRow) + BUTTON_HEIGHT + 2,
            rightX + BUTTON_WIDTH,
            rowY(baseY, nextFreeRow) + 8
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);

        Component signature = Component.translatable(NeoOptiFineLanguageKeys.FOOTER_SIGNATURE);
        guiGraphics.drawString(font, signature, 2, height - 10, 0x808080, false);
        ClassicTooltipRenderer.render(this, children(), font, guiGraphics, mouseX, mouseY, tooltipUpperArea, tooltipLowerArea);
    }

    private <T> void addOptionButton(int x, int y, ClassicOptionSpec<T> spec) {
        addRenderableWidget(ClassicOptionWidgets.createOptionWidget(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, spec));
    }

    private int initShadersMenu(ClassicOptionCatalog catalog, int leftX, int rightX, int baseY) {
        List<ClassicOptionSpec<?>> specs = catalog.menuOptions(menuId);
        addOptionButton(leftX, baseY, specs.get(0));
        Button shaderPacksButton = Button.builder(
            Component.translatable(NeoOptiFineLanguageKeys.OPTION_SHADER_PACKS).copy().append("..."),
            ignored -> minecraft.setScreen(new ShaderScreen(this, options))
        ).bounds(rightX, baseY, BUTTON_WIDTH, BUTTON_HEIGHT).build();
        shaderPacksButton.active = IrisCompat.isAvailable();
        addRenderableWidget(shaderPacksButton);

        Button shaderOptionsButton = Button.builder(
            Component.translatable(NeoOptiFineLanguageKeys.OPTION_SHADER_OPTIONS).copy().append("..."),
            ignored -> IrisCompat.openCurrentShaderPackOptions(minecraft, this)
        ).bounds(leftX, rowY(baseY, 1), BUTTON_WIDTH, BUTTON_HEIGHT).build();
        shaderOptionsButton.active = IrisCompat.isAvailable();
        addRenderableWidget(shaderOptionsButton);
        return 2;
    }

    private static int rowY(int baseY, int rowIndex) {
        return baseY + (rowIndex * ROW_GAP);
    }
}
