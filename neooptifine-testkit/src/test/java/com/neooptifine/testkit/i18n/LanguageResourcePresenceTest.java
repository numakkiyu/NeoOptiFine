package com.neooptifine.testkit.i18n;

import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LanguageResourcePresenceTest {
    @Test
    void languageResourcesAndKeysExist() throws IOException {
        assertTrue(NeoOptiFineLanguageKeys.MENU_VIDEO_SETTINGS.startsWith(NeoOptiFineLanguageKeys.PREFIX));
        assertNotNull(getClass().getResource("/assets/neooptifine/lang/en_us.json"));
        assertNotNull(getClass().getResource("/assets/neooptifine/lang/zh_cn.json"));

        String enUs = new String(
            getClass().getResourceAsStream("/assets/neooptifine/lang/en_us.json").readAllBytes(),
            StandardCharsets.UTF_8
        );
        String zhCn = new String(
            getClass().getResourceAsStream("/assets/neooptifine/lang/zh_cn.json").readAllBytes(),
            StandardCharsets.UTF_8
        );

        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.BUTTON_ABOUT));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_MIPMAP_TYPE));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_ANTIALIASING));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_SIMULATION_DISTANCE));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_TELEMETRY));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_BETTER_GRASS));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_BETTER_SNOW));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_CUSTOM_COLORS));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_CUSTOM_ITEMS));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_CUSTOM_GUI));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_REDSTONE_ANIMATIONS));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.OPTION_ANIMATED_TEXTURES));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.VALUE_DIM));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.VALUE_VERTICAL_SYNC));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.VALUE_UNLIMITED));
        assertTrue(enUs.contains(NeoOptiFineLanguageKeys.VALUE_NEAREST));
        assertTrue(enUs.contains("\"options.graphics.tooltip.1\""));
        assertTrue(enUs.contains("\"of.options.CONNECTED_TEXTURES.tooltip.1\""));
        assertTrue(enUs.contains("\"of.options.ADVANCED_TOOLTIPS.tooltip.1\""));
        assertTrue(enUs.contains("\"options.fullscreen.resolution.tooltip.1\""));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.BUTTON_RESET_VIDEO_SETTINGS));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_ANTIALIASING));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_SIMULATION_DISTANCE));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_TELEMETRY));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_BETTER_GRASS));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_BETTER_SNOW));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_CUSTOM_COLORS));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_CUSTOM_ITEMS));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_CUSTOM_GUI));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_FIREWORK_PARTICLES));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.OPTION_WATER_LAVA_DRIPS));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.VALUE_DIM));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.VALUE_VERTICAL_SYNC));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.VALUE_UNLIMITED));
        assertTrue(zhCn.contains(NeoOptiFineLanguageKeys.VALUE_LINEAR));
        assertTrue(zhCn.contains("\"options.graphics.tooltip.1\""));
        assertTrue(zhCn.contains("\"of.options.CONNECTED_TEXTURES.tooltip.1\""));
        assertTrue(zhCn.contains("\"of.options.ADVANCED_TOOLTIPS.tooltip.1\""));
        assertTrue(zhCn.contains("\"options.fullscreen.resolution.tooltip.1\""));
    }
}
