package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.FabricClassicUiNavigator;
import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.ui.ClassicMenuId;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class VideoScreen extends OptionsSubScreen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COLUMN_GAP = 10;
    private static final int ROW_GAP = 21;
    private ClassicTooltipRenderer.PanelBounds tooltipUpperArea;
    private ClassicTooltipRenderer.PanelBounds tooltipLowerArea;

    public VideoScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, Component.translatable(NeoOptiFineLanguageKeys.MENU_VIDEO_SETTINGS));
    }

    @Override
    protected void init() {
        int leftX = width / 2 - BUTTON_WIDTH - (COLUMN_GAP / 2);
        int rightX = width / 2 + (COLUMN_GAP / 2);
        int baseY = height / 6 - 6;
        List<ClassicOptionSpec<?>> specs = NeoOptiFineClientState.optionCatalog(options).videoOptions();

        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.BUTTON_ABOUT), button ->
                FabricClassicUiNavigator.openAbout(this)
            ).bounds(width - 74, 6, 68, BUTTON_HEIGHT).build()
        );

        addOptionButton(leftX, baseY, specs.get(0));
        addOptionButton(rightX, baseY, specs.get(1));

        addOptionButton(leftX, rowY(baseY, 1), specs.get(2));
        addOptionButton(rightX, rowY(baseY, 1), specs.get(3));

        addOptionButton(leftX, rowY(baseY, 2), specs.get(4));
        addOptionButton(rightX, rowY(baseY, 2), specs.get(5));

        addOptionButton(leftX, rowY(baseY, 3), specs.get(6));
        addOptionButton(rightX, rowY(baseY, 3), specs.get(7));

        addOptionButton(leftX, rowY(baseY, 4), specs.get(8));
        addOptionButton(rightX, rowY(baseY, 4), specs.get(9));

        addOptionButton(leftX, rowY(baseY, 5), specs.get(10));
        addOptionButton(rightX, rowY(baseY, 5), specs.get(11));

        addSubMenuButton(leftX, rowY(baseY, 6), ClassicMenuId.SHADERS);
        addSubMenuButton(rightX, rowY(baseY, 6), ClassicMenuId.QUALITY);

        addSubMenuButton(leftX, rowY(baseY, 7), ClassicMenuId.DETAILS);
        addSubMenuButton(rightX, rowY(baseY, 7), ClassicMenuId.PERFORMANCE);

        addSubMenuButton(leftX, rowY(baseY, 8), ClassicMenuId.ANIMATIONS);
        addSubMenuButton(rightX, rowY(baseY, 8), ClassicMenuId.OTHER);

        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - 200) / 2, rowY(baseY, 9) + 12, 200, BUTTON_HEIGHT)
                .build()
        );

        tooltipUpperArea = ClassicTooltipRenderer.panelBounds(
            leftX,
            baseY - 12,
            rightX + BUTTON_WIDTH,
            rowY(baseY, 5) - 4
        );
        tooltipLowerArea = ClassicTooltipRenderer.panelBounds(
            leftX,
            rowY(baseY, 5) + BUTTON_HEIGHT + 2,
            rightX + BUTTON_WIDTH,
            rowY(baseY, 9) + 8
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);

        Component signature = Component.translatable(NeoOptiFineLanguageKeys.FOOTER_SIGNATURE);
        guiGraphics.drawString(font, signature, 2, height - 10, 0x808080, false);

        Component version = Component.translatable(
            NeoOptiFineLanguageKeys.FOOTER_GAME_VERSION,
            SharedConstants.getCurrentVersion().getName()
        );
        int versionX = width - font.width(version) - 2;
        guiGraphics.drawString(font, version, versionX, height - 10, 0x808080, false);
        ClassicTooltipRenderer.render(this, children(), font, guiGraphics, mouseX, mouseY, tooltipUpperArea, tooltipLowerArea);
    }

    private <T> void addOptionButton(int x, int y, ClassicOptionSpec<T> spec) {
        addRenderableWidget(ClassicOptionWidgets.createOptionWidget(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, spec));
    }

    private void addSubMenuButton(int x, int y, ClassicMenuId menuId) {
        addRenderableWidget(
            Button.builder(
                Component.translatable(menuId.titleKey()).copy().append("..."),
                button -> FabricClassicUiNavigator.openSubMenu(this, options, menuId)
            ).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build()
        );
    }

    private static int rowY(int baseY, int rowIndex) {
        return baseY + (rowIndex * ROW_GAP);
    }
}
