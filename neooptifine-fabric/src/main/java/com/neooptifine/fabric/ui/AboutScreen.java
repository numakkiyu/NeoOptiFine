package com.neooptifine.fabric.ui;

import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class AboutScreen extends Screen {
    private static final String SODIUM_URL = "https://github.com/CaffeineMC/sodium";
    private static final String IRIS_URL = "https://irisshaders.dev";
    private static final String CONTINUITY_URL = "https://modrinth.com/mod/continuity";
    private static final String ETF_URL = "https://modrinth.com/mod/entitytexturefeatures";
    private static final String CIT_RESEWN_URL = "https://modrinth.com/mod/cit-resewn";
    private static final String NEO_SOURCE_URL = "https://github.com/numakkiyu/NeoOptiFine";
    private static final String NEO_ISSUES_URL = "https://github.com/numakkiyu/NeoOptiFine/issues";
    private static final int BUTTON_HEIGHT = 20;
    private static final int CONTAINER_WIDTH = 680;
    private static final int SCREEN_MARGIN = 20;
    private static final int COLUMN_GAP = 16;
    private static final int SECTION_GAP = 14;
    private static final int PARAGRAPH_GAP = 8;
    private static final int BUTTON_GAP = 4;
    private static final int TITLE_COLOR = 0xFFFFFF;
    private static final int SUBTITLE_COLOR = 0xFFCC55;
    private static final int DISCLAIMER_COLOR = 0xFF5555;
    private static final int SECTION_TITLE_COLOR = 0xFFFFFF;
    private static final int BODY_COLOR = 0xD0D0D0;
    private static final int SEPARATOR_COLOR = 0x60FFFFFF;

    private final Screen lastScreen;

    public AboutScreen(Screen lastScreen) {
        super(Component.translatable(NeoOptiFineLanguageKeys.MENU_ABOUT));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        Layout layout = layout();
        int buttonWidth = layout.rightWidth();

        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_SODIUM_SUPPORT), button -> openUrl(SODIUM_URL))
                .bounds(layout.rightX(), coreButtonY(layout, 0), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_IRIS_SITE), button -> openUrl(IRIS_URL))
                .bounds(layout.rightX(), coreButtonY(layout, 1), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_CONTINUITY), button -> openUrl(CONTINUITY_URL))
                .bounds(layout.rightX(), ecosystemButtonY(layout, 0), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_ETF), button -> openUrl(ETF_URL))
                .bounds(layout.rightX(), ecosystemButtonY(layout, 1), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_CIT_RESEWN), button -> openUrl(CIT_RESEWN_URL))
                .bounds(layout.rightX(), ecosystemButtonY(layout, 2), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_SOURCE_REPO), button -> openUrl(NEO_SOURCE_URL))
                .bounds(layout.rightX(), openSourceButtonY(layout, 0), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_BUTTON_ISSUES), button -> openUrl(NEO_ISSUES_URL))
                .bounds(layout.rightX(), openSourceButtonY(layout, 1), buttonWidth, BUTTON_HEIGHT)
                .build()
        );
        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.BUTTON_BACK), button -> onClose())
                .bounds(layout.containerX() + (layout.containerWidth() - 200) / 2, backButtonY(layout), 200, BUTTON_HEIGHT)
                .build()
        );
    }

    @Override
    public void onClose() {
        minecraft.setScreen(lastScreen);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        Layout layout = layout();
        int contentTop = contentTop(layout);

        guiGraphics.drawCenteredString(font, title, width / 2, 16, TITLE_COLOR);
        guiGraphics.drawCenteredString(
            font,
            Component.translatable(NeoOptiFineLanguageKeys.ABOUT_SUBTITLE),
            width / 2,
            30,
            SUBTITLE_COLOR
        );
        drawCenteredWrapped(
            guiGraphics,
            Component.translatable(NeoOptiFineLanguageKeys.ABOUT_DISCLAIMER),
            width / 2,
            44,
            layout.containerWidth() - 32,
            DISCLAIMER_COLOR
        );

        if (!layout.stacked()) {
            guiGraphics.fill(
                layout.rightX() - COLUMN_GAP / 2,
                contentTop - 4,
                layout.rightX() - COLUMN_GAP / 2 + 1,
                Math.max(leftContentBottom(layout), rightContentBottom(layout)) + 6,
                SEPARATOR_COLOR
            );
        }

        drawLeftColumn(guiGraphics, layout, contentTop);
        drawRightColumn(guiGraphics, layout, rightColumnTop(layout));

        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.FOOTER_SIGNATURE), 2, height - 10, 0x808080, false);
        Component version = Component.translatable(
            NeoOptiFineLanguageKeys.FOOTER_GAME_VERSION,
            SharedConstants.getCurrentVersion().getName()
        );
        guiGraphics.drawString(font, version, width - font.width(version) - 2, height - 10, 0x808080, false);
    }

    private void drawLeftColumn(GuiGraphics guiGraphics, Layout layout, int startY) {
        int y = startY;
        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_TITLE), layout.leftX(), y, SECTION_TITLE_COLOR, false);
        y += 18;
        y = drawWrapped(guiGraphics, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_INTRO_1), layout.leftX(), y, layout.leftWidth(), BODY_COLOR);
        y += PARAGRAPH_GAP;
        y = drawWrapped(guiGraphics, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_INTRO_2), layout.leftX(), y, layout.leftWidth(), BODY_COLOR);
        y += SECTION_GAP;
        y = drawWrapped(guiGraphics, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_STACK_RENDER), layout.leftX(), y, layout.leftWidth(), BODY_COLOR);
        y += PARAGRAPH_GAP;
        y = drawWrapped(guiGraphics, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_STACK_MIDDLE), layout.leftX(), y, layout.leftWidth(), BODY_COLOR);
        y += PARAGRAPH_GAP;
        drawWrapped(guiGraphics, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_STACK_NATIVE), layout.leftX(), y, layout.leftWidth(), BODY_COLOR);
    }

    private void drawRightColumn(GuiGraphics guiGraphics, Layout layout, int startY) {
        int y = startY;
        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_RIGHT_TITLE), layout.rightX(), y, SECTION_TITLE_COLOR, false);
        y += 18;
        y = drawWrapped(guiGraphics, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_RIGHT_INTRO), layout.rightX(), y, layout.rightWidth(), BODY_COLOR);
        y += SECTION_GAP;

        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_RIGHT_CORE_TITLE), layout.rightX(), y, SECTION_TITLE_COLOR, false);
        y = coreButtonY(layout, 1) + BUTTON_HEIGHT + SECTION_GAP;

        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_RIGHT_ECOSYSTEM_TITLE), layout.rightX(), y, SECTION_TITLE_COLOR, false);
        y = ecosystemButtonY(layout, 2) + BUTTON_HEIGHT + SECTION_GAP;

        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.ABOUT_RIGHT_OPEN_SOURCE_TITLE), layout.rightX(), y, SECTION_TITLE_COLOR, false);
    }

    private int contentTop(Layout layout) {
        return 44 + wrappedHeight(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_DISCLAIMER), layout.containerWidth() - 32) + 14;
    }

    private int leftContentBottom(Layout layout) {
        int y = contentTop(layout) + 18;
        y = wrappedEnd(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_INTRO_1), layout.leftWidth(), y);
        y += PARAGRAPH_GAP;
        y = wrappedEnd(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_INTRO_2), layout.leftWidth(), y);
        y += SECTION_GAP;
        y = wrappedEnd(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_STACK_RENDER), layout.leftWidth(), y);
        y += PARAGRAPH_GAP;
        y = wrappedEnd(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_STACK_MIDDLE), layout.leftWidth(), y);
        y += PARAGRAPH_GAP;
        return wrappedEnd(Component.translatable(NeoOptiFineLanguageKeys.ABOUT_LEFT_STACK_NATIVE), layout.leftWidth(), y);
    }

    private int rightColumnTop(Layout layout) {
        if (!layout.stacked()) {
            return contentTop(layout);
        }
        return leftContentBottom(layout) + SECTION_GAP + 4;
    }

    private int rightIntroBottom(Layout layout) {
        return wrappedEnd(
            Component.translatable(NeoOptiFineLanguageKeys.ABOUT_RIGHT_INTRO),
            layout.rightWidth(),
            rightColumnTop(layout) + 18
        );
    }

    private int coreTitleY(Layout layout) {
        return rightIntroBottom(layout) + SECTION_GAP;
    }

    private int coreButtonY(Layout layout, int index) {
        return coreTitleY(layout) + 14 + index * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    private int ecosystemTitleY(Layout layout) {
        return coreButtonY(layout, 1) + BUTTON_HEIGHT + SECTION_GAP;
    }

    private int ecosystemButtonY(Layout layout, int index) {
        return ecosystemTitleY(layout) + 14 + index * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    private int openSourceTitleY(Layout layout) {
        return ecosystemButtonY(layout, 2) + BUTTON_HEIGHT + SECTION_GAP;
    }

    private int openSourceButtonY(Layout layout, int index) {
        return openSourceTitleY(layout) + 14 + index * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    private int rightContentBottom(Layout layout) {
        return openSourceButtonY(layout, 1) + BUTTON_HEIGHT;
    }

    private int backButtonY(Layout layout) {
        return Math.max(leftContentBottom(layout), rightContentBottom(layout)) + 18;
    }

    private int drawWrapped(GuiGraphics guiGraphics, Component text, int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = font.split(text, width);
        int drawY = y;
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawString(font, line, x, drawY, color, false);
            drawY += 10;
        }
        return drawY;
    }

    private void drawCenteredWrapped(GuiGraphics guiGraphics, Component text, int centerX, int y, int width, int color) {
        List<FormattedCharSequence> lines = font.split(text, width);
        int drawY = y;
        for (FormattedCharSequence line : lines) {
            int lineWidth = font.width(line);
            guiGraphics.drawString(font, line, centerX - lineWidth / 2, drawY, color, false);
            drawY += 10;
        }
    }

    private int wrappedHeight(Component text, int width) {
        return font.split(text, width).size() * 10;
    }

    private int wrappedEnd(Component text, int width, int startY) {
        return startY + wrappedHeight(text, width);
    }

    private Layout layout() {
        int containerWidth = Math.min(CONTAINER_WIDTH, Math.max(320, width - SCREEN_MARGIN * 2));
        int containerX = (width - containerWidth) / 2;
        boolean stacked = containerWidth < 560;
        int leftWidth;
        int rightWidth;
        int rightX;

        if (stacked) {
            leftWidth = containerWidth;
            rightWidth = containerWidth;
            rightX = containerX;
        } else {
            leftWidth = (containerWidth - COLUMN_GAP) * 65 / 100;
            rightWidth = containerWidth - leftWidth - COLUMN_GAP;
            rightX = containerX + leftWidth + COLUMN_GAP;
        }

        return new Layout(containerX, containerWidth, containerX, leftWidth, rightX, rightWidth, stacked);
    }

    private static void openUrl(String url) {
        Util.getPlatform().openUri(url);
    }

    private record Layout(
        int containerX,
        int containerWidth,
        int leftX,
        int leftWidth,
        int rightX,
        int rightWidth,
        boolean stacked
    ) {
    }
}
