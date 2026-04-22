package com.neooptifine.testkit.config;

import com.neooptifine.config.AutosaveInterval;
import com.neooptifine.config.NeoOptiFineConfig;
import com.neooptifine.config.ScreenshotSize;
import com.neooptifine.config.TimeControlMode;
import com.neooptifine.quality.AntialiasingMode;
import com.neooptifine.quality.BetterGrassMode;
import com.neooptifine.quality.ConnectedTexturesMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NeoOptiFineConfigTest {
    @Test
    void smoothLightingLevelDefaultsToMaximum() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        assertEquals(1.0D, config.smoothLightingLevel());
    }

    @Test
    void smoothLightingLevelCanBeStoredForClassicFacadeState() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        config.setSmoothLightingLevel(0.42D);

        assertEquals(0.42D, config.smoothLightingLevel());
    }

    @Test
    void heldItemTooltipsDefaultToEnabledForClassicDetailParity() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        assertEquals(true, config.heldItemTooltipsEnabled());
    }

    @Test
    void heldItemTooltipsCanBeDisabledInNeoConfig() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        config.setHeldItemTooltipsEnabled(false);

        assertEquals(false, config.heldItemTooltipsEnabled());
    }

    @Test
    void voidParticlesDefaultToEnabledForClassicAnimationParity() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        assertEquals(true, config.voidParticlesEnabled());
    }

    @Test
    void voidParticlesCanBeDisabledInNeoConfig() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        config.setVoidParticlesEnabled(false);

        assertEquals(false, config.voidParticlesEnabled());
    }

    @Test
    void otherScreenFacadeDefaultsMatchClassicStartingState() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        assertEquals(TimeControlMode.DEFAULT, config.timeControlMode());
        assertEquals(AutosaveInterval.SIX_MINUTES, config.autosaveInterval());
        assertEquals(ScreenshotSize.DEFAULT, config.screenshotSize());
    }

    @Test
    void qualityFacadeDefaultsMatchCurrentBridgePlan() {
        NeoOptiFineConfig config = new NeoOptiFineConfig();

        assertEquals(AntialiasingMode.OFF, config.antialiasingMode());
        assertEquals(true, config.emissiveTexturesEnabled());
        assertEquals(true, config.randomEntitiesEnabled());
        assertEquals(BetterGrassMode.OFF, config.betterGrassMode());
        assertEquals(false, config.betterSnowEnabled());
        assertEquals(true, config.customFontsEnabled());
        assertEquals(true, config.customColorsEnabled());
        assertEquals(ConnectedTexturesMode.FANCY, config.connectedTexturesMode());
        assertEquals(false, config.naturalTexturesEnabled());
        assertEquals(true, config.customSkyEnabled());
        assertEquals(true, config.customItemsEnabled());
        assertEquals(false, config.customEntityModelsEnabled());
        assertEquals(true, config.customGuiEnabled());
    }
}
