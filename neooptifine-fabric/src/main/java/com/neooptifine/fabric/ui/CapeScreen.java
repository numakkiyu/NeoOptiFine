package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import java.net.URI;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class CapeScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COLUMN_GAP = 10;

    private final Screen parent;

    public CapeScreen(Screen parent) {
        super(Component.translatable(NeoOptiFineLanguageKeys.MENU_CAPE));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int leftX = width / 2 - BUTTON_WIDTH - (COLUMN_GAP / 2);
        int rightX = width / 2 + (COLUMN_GAP / 2);
        int topY = height / 4;

        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.OPTION_OPEN_CAPE_EDITOR), ignored ->
                Util.getPlatform().openUri(URI.create(Component.translatable(NeoOptiFineLanguageKeys.LINK_CAPE_EDITOR).getString()))
            ).bounds(leftX, topY, BUTTON_WIDTH, BUTTON_HEIGHT).build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.OPTION_RELOAD_CAPE), ignored ->
                NeoOptiFineClientState.capeManager().reloadAll()
            ).bounds(rightX, topY, BUTTON_WIDTH, BUTTON_HEIGHT).build()
        );
        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, ignored -> onClose())
                .bounds((width - 200) / 2, topY + 80, 200, BUTTON_HEIGHT)
                .build()
        );
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(font, title, width / 2, 20, 0xFFFFFF);
    }
}
