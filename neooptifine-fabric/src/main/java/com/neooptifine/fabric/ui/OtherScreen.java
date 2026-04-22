package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.mapping.ClassicOptionController;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class OtherScreen extends OptionsSubScreen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COLUMN_GAP = 10;
    private static final int ROW_GAP = 21;
    private static final int FULL_WIDTH = 310;
    private ClassicTooltipRenderer.PanelBounds tooltipUpperArea;
    private ClassicTooltipRenderer.PanelBounds tooltipLowerArea;

    public OtherScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, Component.translatable(NeoOptiFineLanguageKeys.MENU_OTHER));
    }

    @Override
    protected void init() {
        int leftX = width / 2 - BUTTON_WIDTH - (COLUMN_GAP / 2);
        int rightX = width / 2 + (COLUMN_GAP / 2);
        int baseY = height / 6 - 6;
        ClassicOptionCatalog catalog = NeoOptiFineClientState.optionCatalog(options);
        List<ClassicOptionSpec<?>> specs = catalog.menuOptions(com.neooptifine.ui.ClassicMenuId.OTHER);
        int fullscreenModeRow = (specs.size() + 1) / 2;

        for (int index = 0; index < specs.size(); index++) {
            int x = (index % 2 == 0) ? leftX : rightX;
            int y = rowY(baseY, index / 2);
            addRenderableWidget(ClassicOptionWidgets.createOptionWidget(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, specs.get(index)));
        }

        addRenderableWidget(
            ClassicOptionWidgets.createOptionWidget(
                (width - FULL_WIDTH) / 2,
                rowY(baseY, fullscreenModeRow),
                FULL_WIDTH,
                BUTTON_HEIGHT,
                createFullscreenModeSpec(catalog)
            )
        );

        addRenderableWidget(
            Button.builder(Component.translatable(NeoOptiFineLanguageKeys.BUTTON_RESET_VIDEO_SETTINGS), button ->
                minecraft.setScreen(new ConfirmScreen(result -> {
                    if (result) {
                        catalog.resetVideoSettings();
                        minecraft.setScreen(new OtherScreen(lastScreen, options));
                    } else {
                        minecraft.setScreen(this);
                    }
                }, Component.translatable(NeoOptiFineLanguageKeys.BUTTON_RESET_VIDEO_SETTINGS), Component.translatable(NeoOptiFineLanguageKeys.MESSAGE_RESET_VIDEO_SETTINGS)))
            ).bounds((width - 200) / 2, rowY(baseY, fullscreenModeRow + 1) + 12, 200, BUTTON_HEIGHT).build()
        );
        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - 200) / 2, rowY(baseY, fullscreenModeRow + 2) + 12, 200, BUTTON_HEIGHT)
                .build()
        );

        int splitRow = Math.max(1, fullscreenModeRow - 1);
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
            rowY(baseY, fullscreenModeRow + 2) + 8
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable(NeoOptiFineLanguageKeys.FOOTER_SIGNATURE), 2, height - 10, 0x808080, false);
        ClassicTooltipRenderer.render(this, children(), font, guiGraphics, mouseX, mouseY, tooltipUpperArea, tooltipLowerArea);
    }

    private static int rowY(int baseY, int rowIndex) {
        return baseY + (rowIndex * ROW_GAP);
    }

    private ClassicOptionSpec<String> createFullscreenModeSpec(ClassicOptionCatalog catalog) {
        ClassicOptionController<String> controller = new ClassicOptionController<>(
            "fullscreen_mode",
            NeoOptiFineLanguageKeys.OPTION_FULLSCREEN_MODE,
            "minecraft",
            this::readFullscreenModeKey,
            this::saveFullscreenModeKey,
            current -> {
                List<String> values = availableFullscreenModeKeys();
                int currentIndex = values.indexOf(current);
                if (currentIndex < 0) {
                    return values.get(0);
                }
                return values.get((currentIndex + 1) % values.size());
            },
            () -> minecraft != null ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE
        );
        catalog.mapper().register(controller);
        return new ClassicOptionSpec<>(
            catalog.mapper(),
            controller,
            ClassicOptionValueFormatter::fullscreenMode,
            ClassicSliderAdapters.discreteValues(availableFullscreenModeKeys()),
            ClassicOptionTooltips.resolve("fullscreen_mode")
        );
    }

    private String readFullscreenModeKey() {
        Window window = minecraft.getWindow();
        String currentKey = window.getPreferredFullscreenVideoMode()
            .map(OtherScreen::videoModeKey)
            .orElse("");
        return availableFullscreenModeKeys().contains(currentKey) ? currentKey : "";
    }

    private void saveFullscreenModeKey(String modeKey) {
        Window window = minecraft.getWindow();
        if (modeKey == null || modeKey.isBlank()) {
            window.setPreferredFullscreenVideoMode(Optional.empty());
        } else {
            for (VideoMode mode : availableFullscreenModes(window)) {
                if (videoModeKey(mode).equals(modeKey)) {
                    window.setPreferredFullscreenVideoMode(Optional.of(mode));
                    break;
                }
            }
        }
        window.changeFullscreenVideoMode();
        options.fullscreenVideoModeString = window.getPreferredFullscreenVideoMode().map(VideoMode::toString).orElse("");
        options.save();
    }

    private List<String> availableFullscreenModeKeys() {
        List<String> keys = new ArrayList<>();
        keys.add("");
        for (VideoMode mode : availableFullscreenModes(minecraft.getWindow())) {
            keys.add(videoModeKey(mode));
        }
        return List.copyOf(keys);
    }

    private static List<VideoMode> availableFullscreenModes(Window window) {
        Monitor monitor = window.findBestMonitor();
        if (monitor == null) {
            return List.of();
        }

        Map<String, VideoMode> distinctModes = new LinkedHashMap<>();
        for (int index = 0; index < monitor.getModeCount(); index++) {
            VideoMode mode = monitor.getMode(index);
            distinctModes.putIfAbsent(videoModeKey(mode), mode);
        }
        return new ArrayList<>(distinctModes.values());
    }

    private static String videoModeKey(VideoMode mode) {
        return mode.getWidth() + "x" + mode.getHeight() + "@" + mode.getRefreshRate();
    }
}
