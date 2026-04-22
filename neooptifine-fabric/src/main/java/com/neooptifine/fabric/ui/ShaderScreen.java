package com.neooptifine.fabric.ui;

import com.mojang.blaze3d.platform.GlUtil;
import com.neooptifine.fabric.compat.IrisCompat;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ShaderScreen extends OptionsSubScreen {
    private static final String OFF_SHADER_PACK = "";
    private static final String SHADER_PACKS_URL = "https://modrinth.com/shaders";
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SMALL_BUTTON_WIDTH = 20;
    private static final int SIDE_MARGIN = 20;
    private static final int SIDE_GAP = 18;
    private static final int RIGHT_ROW_GAP = 39;
    private static final int LIST_TOP = 40;
    private static final int LIST_BOTTOM_OFFSET = 62;
    private static final int FOOTER_TEXT_OFFSET = 44;
    private static final int PANEL_BORDER = 1;

    private ShaderPackList shaderPackList;
    private Button shaderOptionsButton;
    private Component statusMessage = CommonComponents.EMPTY;
    private String appliedShaderPack = OFF_SHADER_PACK;
    private String pendingShaderPack = OFF_SHADER_PACK;

    public ShaderScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, Component.translatable(NeoOptiFineLanguageKeys.MENU_SHADERS));
    }

    @Override
    protected void init() {
        IrisCompat.ensureCurrentShaderCompatibleGraphicsMode();
        appliedShaderPack = IrisCompat.selectedShaderPackName();
        pendingShaderPack = appliedShaderPack;

        int rightX = width - SIDE_MARGIN - BUTTON_WIDTH;
        int leftX = SIDE_MARGIN;
        int listRight = rightX - SIDE_GAP;
        int listWidth = Math.max(220, listRight - leftX);
        int listBottom = Math.max(LIST_TOP + 70, height - LIST_BOTTOM_OFFSET);

        shaderPackList = new ShaderPackList(leftX, LIST_TOP, listWidth, listBottom);
        shaderPackList.active = IrisCompat.isAvailable();
        addRenderableWidget(shaderPackList);

        int rightY = LIST_TOP;
        addRenderableWidget(unavailableShaderButton(rightX, rightY, NeoOptiFineLanguageKeys.OPTION_ANTIALIASING, Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF)));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP, NeoOptiFineLanguageKeys.OPTION_SHADER_NORMAL_MAP, Component.translatable("options.on")));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP * 2, NeoOptiFineLanguageKeys.OPTION_SHADER_SPECULAR_MAP, Component.translatable("options.on")));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP * 3, NeoOptiFineLanguageKeys.OPTION_SHADER_RENDER_QUALITY, Component.literal("1x")));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP * 4, NeoOptiFineLanguageKeys.OPTION_SHADER_SHADOW_QUALITY, Component.literal("1x")));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP * 5, NeoOptiFineLanguageKeys.OPTION_SHADER_HAND_DEPTH, Component.literal("1x")));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP * 6, NeoOptiFineLanguageKeys.OPTION_SHADER_OLD_HAND_LIGHT, Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT)));
        addRenderableWidget(unavailableShaderButton(rightX, rightY + RIGHT_ROW_GAP * 7, NeoOptiFineLanguageKeys.OPTION_SHADER_OLD_LIGHTING, Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT)));

        int bottomY = height - 27;
        Button openFolderButton = Button.builder(
            Component.translatable(NeoOptiFineLanguageKeys.BUTTON_SHADER_PACK_FOLDER),
            button -> openShaderPackFolder()
        ).bounds(leftX, bottomY, BUTTON_WIDTH, BUTTON_HEIGHT).build();
        openFolderButton.active = IrisCompat.isAvailable();
        addRenderableWidget(openFolderButton);

        Button browseButton = Button.builder(
            Component.translatable(NeoOptiFineLanguageKeys.BUTTON_SHADER_BROWSE),
            button -> Util.getPlatform().openUri(SHADER_PACKS_URL)
        ).bounds(leftX + BUTTON_WIDTH + 4, bottomY, SMALL_BUTTON_WIDTH, BUTTON_HEIGHT).build();
        browseButton.setTooltip(Tooltip.create(Component.translatable(NeoOptiFineLanguageKeys.TOOLTIP_SHADER_BROWSE)));
        addRenderableWidget(browseButton);

        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - BUTTON_WIDTH) / 2, bottomY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build()
        );

        shaderOptionsButton = Button.builder(
            Component.translatable(NeoOptiFineLanguageKeys.OPTION_SHADER_OPTIONS).copy().append("..."),
            button -> openShaderOptions()
        ).bounds(rightX, bottomY, BUTTON_WIDTH, BUTTON_HEIGHT).build();
        addRenderableWidget(shaderOptionsButton);

        refreshShaderOptionsButton();
    }

    @Override
    public void onClose() {
        if (!applyPendingShaderPack()) {
            statusMessage = Component.translatable(NeoOptiFineLanguageKeys.MESSAGE_SHADER_APPLY_FAILED);
            return;
        }

        minecraft.setScreen(lastScreen);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);

        if (!statusMessage.equals(CommonComponents.EMPTY)) {
            guiGraphics.drawCenteredString(font, statusMessage, width / 2, 28, 0xFF8080);
        }

        Component openGlInfo = Component.literal("OpenGL: " + GlUtil.getOpenGLVersion() + ", " + GlUtil.getRenderer());
        guiGraphics.drawCenteredString(font, openGlInfo, width / 2, height - FOOTER_TEXT_OFFSET, 0x808080);
    }

    private Button unavailableShaderButton(int x, int y, String labelKey, Component value) {
        Button button = Button.builder(
            ClassicOptionValueFormatter.formatOptionValue(labelKey, value),
            ignored -> {
            }
        ).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build();
        button.active = false;
        button.setTooltip(Tooltip.create(Component.translatable(NeoOptiFineLanguageKeys.TOOLTIP_SHADER_OPTION_UNAVAILABLE)));
        return button;
    }

    private void selectPendingShaderPack(String shaderPackName) {
        pendingShaderPack = shaderPackName;
        refreshShaderOptionsButton();
        statusMessage = CommonComponents.EMPTY;
    }

    private void refreshShaderOptionsButton() {
        boolean active = IrisCompat.isAvailable() && !pendingShaderPack.isEmpty();
        shaderOptionsButton.active = active;
        if (active) {
            shaderOptionsButton.setTooltip(null);
        } else {
            shaderOptionsButton.setTooltip(Tooltip.create(Component.translatable(NeoOptiFineLanguageKeys.TOOLTIP_SHADER_OPTIONS_UNAVAILABLE)));
        }
    }

    private boolean applyPendingShaderPack() {
        if (!IrisCompat.isAvailable()) {
            return pendingShaderPack.isEmpty();
        }
        if (pendingShaderPack.equals(appliedShaderPack) && (pendingShaderPack.isEmpty() || IrisCompat.areShadersEnabled())) {
            return true;
        }

        boolean updated = IrisCompat.applyShaderPackSelection(pendingShaderPack);
        if (updated) {
            appliedShaderPack = pendingShaderPack;
        }
        return updated;
    }

    private void openShaderOptions() {
        if (!applyPendingShaderPack()) {
            statusMessage = Component.translatable(NeoOptiFineLanguageKeys.MESSAGE_SHADER_APPLY_FAILED);
            return;
        }

        statusMessage = CommonComponents.EMPTY;
        IrisCompat.openCurrentShaderPackOptions(minecraft, this);
    }

    private void openShaderPackFolder() {
        if (!IrisCompat.isAvailable()) {
            return;
        }

        try {
            Path shaderPackDirectory = IrisCompat.shaderPackDirectory();
            java.nio.file.Files.createDirectories(shaderPackDirectory);
            Util.getPlatform().openUri(shaderPackDirectory.toUri());
        } catch (ReflectiveOperationException | java.io.IOException exception) {
            statusMessage = Component.translatable(NeoOptiFineLanguageKeys.MESSAGE_SHADER_APPLY_FAILED);
        }
    }

    private final class ShaderPackList extends ObjectSelectionList<ShaderPackEntry> {
        private static final int ITEM_HEIGHT = 30;

        ShaderPackList(int x, int top, int width, int bottom) {
            super(net.minecraft.client.Minecraft.getInstance(), width, bottom - top, top, ITEM_HEIGHT);
            setX(x);
            setRenderBackground(false);
            centerListVertically = false;
            reloadEntries();
        }

        void reloadEntries() {
            clearEntries();
            addEntry(new ShaderPackEntry(OFF_SHADER_PACK, Component.translatable(NeoOptiFineLanguageKeys.VALUE_DISABLED)));
            for (String shaderPack : IrisCompat.listShaderPacks()) {
                addEntry(new ShaderPackEntry(shaderPack, Component.literal(shaderPack)));
            }

            if (children().stream().noneMatch(entry -> entry.shaderPackName.equals(pendingShaderPack))) {
                pendingShaderPack = OFF_SHADER_PACK;
            }

            children().stream()
                .filter(entry -> entry.shaderPackName.equals(pendingShaderPack))
                .findFirst()
                .ifPresent(this::setSelected);
        }

        @Override
        public int getRowWidth() {
            return getWidth() - 22;
        }

        @Override
        protected int getScrollbarPosition() {
            return getRight() - 8;
        }

        @Override
        protected boolean isSelectedItem(int index) {
            return false;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            guiGraphics.setColor(0.42F, 0.42F, 0.42F, 1.0F);
            guiGraphics.blit(
                Screen.BACKGROUND_LOCATION,
                getX(),
                getY(),
                getX() / 32.0F,
                getY() / 32.0F,
                getWidth(),
                getHeight(),
                32,
                32
            );
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            guiGraphics.fill(getX(), getY(), getRight(), getBottom(), 0x3A000000);
            guiGraphics.fill(getX(), getY(), getRight(), getY() + PANEL_BORDER, 0xFF808080);
            guiGraphics.fill(getX(), getBottom() - PANEL_BORDER, getRight(), getBottom(), 0xFF808080);
            guiGraphics.fill(getX(), getY(), getX() + PANEL_BORDER, getBottom(), 0xFF808080);
            guiGraphics.fill(getRight() - PANEL_BORDER, getY(), getRight(), getBottom(), 0xFF808080);
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    private final class ShaderPackEntry extends ObjectSelectionList.Entry<ShaderPackEntry> {
        private final String shaderPackName;
        private final Component label;

        private ShaderPackEntry(String shaderPackName, Component label) {
            this.shaderPackName = shaderPackName;
            this.label = label;
        }

        @Override
        public Component getNarration() {
            return label;
        }

        @Override
        public void render(
            GuiGraphics guiGraphics,
            int index,
            int y,
            int x,
            int width,
            int height,
            int mouseX,
            int mouseY,
            boolean hovered,
            float partialTick
        ) {
            boolean selected = pendingShaderPack.equals(shaderPackName);
            int borderColor = selected ? 0xFFFFFFFF : 0xFFB0B0B0;
            int fillColor = selected ? 0xFF000000 : 0xE0101010;
            int rowTop = y + 2;
            int rowBottom = y + height - 2;

            guiGraphics.fill(x, rowTop, x + width, rowBottom, borderColor);
            guiGraphics.fill(x + 1, rowTop + 1, x + width - 1, rowBottom - 1, fillColor);
            guiGraphics.drawCenteredString(font, label, x + width / 2, y + 6, selected ? 0xFFFFFF : 0xD0D0D0);

            if (shaderPackName.isEmpty()) {
                guiGraphics.drawCenteredString(
                    font,
                    Component.translatable(NeoOptiFineLanguageKeys.VALUE_EMBEDDED),
                    x + width / 2,
                    y + 17,
                    0xC0C0C0
                );
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0 || !shaderPackList.active) {
                return false;
            }

            shaderPackList.setSelected(this);
            selectPendingShaderPack(shaderPackName);
            return true;
        }
    }
}
