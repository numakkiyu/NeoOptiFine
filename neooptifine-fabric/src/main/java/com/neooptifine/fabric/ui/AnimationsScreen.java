package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class AnimationsScreen extends OptionsSubScreen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COLUMN_GAP = 10;
    private static final int ROW_GAP = 21;

    public AnimationsScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, Component.translatable(NeoOptiFineLanguageKeys.MENU_ANIMATIONS));
    }

    @Override
    protected void init() {
        int leftX = width / 2 - BUTTON_WIDTH - (COLUMN_GAP / 2);
        int rightX = width / 2 + (COLUMN_GAP / 2);
        int baseY = height / 6 - 6;
        ClassicOptionCatalog catalog = NeoOptiFineClientState.optionCatalog(options);
        List<ClassicOptionSpec<?>> specs = catalog.menuOptions(com.neooptifine.ui.ClassicMenuId.ANIMATIONS);

        for (int index = 0; index < specs.size(); index++) {
            int x = (index % 2 == 0) ? leftX : rightX;
            int y = rowY(baseY, index / 2);
            addRenderableWidget(ClassicOptionWidgets.createOptionWidget(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, specs.get(index)));
        }

        int actionButtonWidth = (BUTTON_WIDTH - COLUMN_GAP) / 2;
        int actionsY = rowY(baseY, 9) + 12;
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.BUTTON_ALL_ON), button -> {
                catalog.setAllAnimations(true);
                minecraft.setScreen(new AnimationsScreen(lastScreen, options));
            }).bounds(leftX, actionsY, actionButtonWidth, BUTTON_HEIGHT).build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.BUTTON_ALL_OFF), button -> {
                catalog.setAllAnimations(false);
                minecraft.setScreen(new AnimationsScreen(lastScreen, options));
            }).bounds(leftX + actionButtonWidth + COLUMN_GAP, actionsY, actionButtonWidth, BUTTON_HEIGHT).build()
        );
        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(rightX, actionsY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build()
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.FOOTER_SIGNATURE), 2, height - 10, 0x808080, false);
    }

    private static int rowY(int baseY, int rowIndex) {
        return baseY + (rowIndex * ROW_GAP);
    }
}
