package com.neooptifine.config;

import com.neooptifine.dynamiclights.DynamicLightsMode;
import com.neooptifine.quality.AntialiasingMode;
import com.neooptifine.quality.BetterGrassMode;
import com.neooptifine.quality.ConnectedTexturesMode;

public final class NeoOptiFineConfig {
    private VersionLine activeVersionLine = VersionLine.MC_1_20_4;
    private boolean classicUiEnabled = true;
    private boolean capeEnabled = true;
    private Boolean heldItemTooltipsEnabled = Boolean.TRUE;
    private boolean voidParticlesEnabled = true;
    private boolean showFpsEnabled = false;
    private boolean lagometerEnabled = true;
    private DynamicLightsMode dynamicLightsMode = DynamicLightsMode.OFF;
    private boolean zoomEnabled = true;
    private double zoomFactor = 0.25D;
    private int zoomSmoothingMs = 120;
    private double zoomSensitivityMultiplier = 0.35D;
    private double smoothLightingLevel = 1.0D;
    private MipmapSamplingMode mipmapSamplingMode = MipmapSamplingMode.DEFAULT;
    private int anisotropicFilteringLevel = 1;
    private AntialiasingMode antialiasingMode = AntialiasingMode.OFF;
    private Boolean emissiveTexturesEnabled = Boolean.TRUE;
    private Boolean randomEntitiesEnabled = Boolean.TRUE;
    private BetterGrassMode betterGrassMode = BetterGrassMode.OFF;
    private Boolean betterSnowEnabled = Boolean.FALSE;
    private Boolean customFontsEnabled = Boolean.TRUE;
    private Boolean customColorsEnabled = Boolean.TRUE;
    private ConnectedTexturesMode connectedTexturesMode = ConnectedTexturesMode.FANCY;
    private Boolean naturalTexturesEnabled = Boolean.FALSE;
    private Boolean customSkyEnabled = Boolean.TRUE;
    private Boolean customItemsEnabled = Boolean.TRUE;
    private Boolean customEntityModelsEnabled = Boolean.FALSE;
    private Boolean customGuiEnabled = Boolean.TRUE;
    private TimeControlMode timeControlMode = TimeControlMode.DEFAULT;
    private AutosaveInterval autosaveInterval = AutosaveInterval.SIX_MINUTES;
    private ScreenshotSize screenshotSize = ScreenshotSize.DEFAULT;

    public VersionLine activeVersionLine() {
        return activeVersionLine;
    }

    public void setActiveVersionLine(VersionLine activeVersionLine) {
        this.activeVersionLine = activeVersionLine;
    }

    public boolean classicUiEnabled() {
        return classicUiEnabled;
    }

    public void setClassicUiEnabled(boolean classicUiEnabled) {
        this.classicUiEnabled = classicUiEnabled;
    }

    public boolean capeEnabled() {
        return capeEnabled;
    }

    public void setCapeEnabled(boolean capeEnabled) {
        this.capeEnabled = capeEnabled;
    }

    public boolean heldItemTooltipsEnabled() {
        return Boolean.TRUE.equals(heldItemTooltipsEnabled);
    }

    public Boolean heldItemTooltipsEnabledRaw() {
        return heldItemTooltipsEnabled;
    }

    public void setHeldItemTooltipsEnabled(boolean heldItemTooltipsEnabled) {
        this.heldItemTooltipsEnabled = heldItemTooltipsEnabled;
    }

    public boolean voidParticlesEnabled() {
        return voidParticlesEnabled;
    }

    public void setVoidParticlesEnabled(boolean voidParticlesEnabled) {
        this.voidParticlesEnabled = voidParticlesEnabled;
    }

    public boolean showFpsEnabled() {
        return showFpsEnabled;
    }

    public void setShowFpsEnabled(boolean showFpsEnabled) {
        this.showFpsEnabled = showFpsEnabled;
    }

    public boolean lagometerEnabled() {
        return lagometerEnabled;
    }

    public void setLagometerEnabled(boolean lagometerEnabled) {
        this.lagometerEnabled = lagometerEnabled;
    }

    public DynamicLightsMode dynamicLightsMode() {
        return dynamicLightsMode;
    }

    public void setDynamicLightsMode(DynamicLightsMode dynamicLightsMode) {
        this.dynamicLightsMode = dynamicLightsMode;
    }

    public boolean zoomEnabled() {
        return zoomEnabled;
    }

    public void setZoomEnabled(boolean zoomEnabled) {
        this.zoomEnabled = zoomEnabled;
    }

    public double zoomFactor() {
        return zoomFactor;
    }

    public void setZoomFactor(double zoomFactor) {
        this.zoomFactor = zoomFactor;
    }

    public int zoomSmoothingMs() {
        return zoomSmoothingMs;
    }

    public void setZoomSmoothingMs(int zoomSmoothingMs) {
        this.zoomSmoothingMs = zoomSmoothingMs;
    }

    public double zoomSensitivityMultiplier() {
        return zoomSensitivityMultiplier;
    }

    public void setZoomSensitivityMultiplier(double zoomSensitivityMultiplier) {
        this.zoomSensitivityMultiplier = zoomSensitivityMultiplier;
    }

    public double smoothLightingLevel() {
        return smoothLightingLevel;
    }

    public void setSmoothLightingLevel(double smoothLightingLevel) {
        this.smoothLightingLevel = smoothLightingLevel;
    }

    public MipmapSamplingMode mipmapSamplingMode() {
        return mipmapSamplingMode;
    }

    public void setMipmapSamplingMode(MipmapSamplingMode mipmapSamplingMode) {
        this.mipmapSamplingMode = mipmapSamplingMode;
    }

    public int anisotropicFilteringLevel() {
        return anisotropicFilteringLevel;
    }

    public void setAnisotropicFilteringLevel(int anisotropicFilteringLevel) {
        this.anisotropicFilteringLevel = anisotropicFilteringLevel;
    }

    public AntialiasingMode antialiasingMode() {
        return antialiasingMode;
    }

    public void setAntialiasingMode(AntialiasingMode antialiasingMode) {
        this.antialiasingMode = antialiasingMode;
    }

    public boolean emissiveTexturesEnabled() {
        return Boolean.TRUE.equals(emissiveTexturesEnabled);
    }

    public Boolean emissiveTexturesEnabledRaw() {
        return emissiveTexturesEnabled;
    }

    public void setEmissiveTexturesEnabled(boolean emissiveTexturesEnabled) {
        this.emissiveTexturesEnabled = emissiveTexturesEnabled;
    }

    public boolean randomEntitiesEnabled() {
        return Boolean.TRUE.equals(randomEntitiesEnabled);
    }

    public Boolean randomEntitiesEnabledRaw() {
        return randomEntitiesEnabled;
    }

    public void setRandomEntitiesEnabled(boolean randomEntitiesEnabled) {
        this.randomEntitiesEnabled = randomEntitiesEnabled;
    }

    public BetterGrassMode betterGrassMode() {
        return betterGrassMode;
    }

    public void setBetterGrassMode(BetterGrassMode betterGrassMode) {
        this.betterGrassMode = betterGrassMode;
    }

    public boolean betterSnowEnabled() {
        return Boolean.TRUE.equals(betterSnowEnabled);
    }

    public Boolean betterSnowEnabledRaw() {
        return betterSnowEnabled;
    }

    public void setBetterSnowEnabled(boolean betterSnowEnabled) {
        this.betterSnowEnabled = betterSnowEnabled;
    }

    public boolean customFontsEnabled() {
        return Boolean.TRUE.equals(customFontsEnabled);
    }

    public Boolean customFontsEnabledRaw() {
        return customFontsEnabled;
    }

    public void setCustomFontsEnabled(boolean customFontsEnabled) {
        this.customFontsEnabled = customFontsEnabled;
    }

    public boolean customColorsEnabled() {
        return Boolean.TRUE.equals(customColorsEnabled);
    }

    public Boolean customColorsEnabledRaw() {
        return customColorsEnabled;
    }

    public void setCustomColorsEnabled(boolean customColorsEnabled) {
        this.customColorsEnabled = customColorsEnabled;
    }

    public ConnectedTexturesMode connectedTexturesMode() {
        return connectedTexturesMode;
    }

    public void setConnectedTexturesMode(ConnectedTexturesMode connectedTexturesMode) {
        this.connectedTexturesMode = connectedTexturesMode;
    }

    public boolean naturalTexturesEnabled() {
        return Boolean.TRUE.equals(naturalTexturesEnabled);
    }

    public Boolean naturalTexturesEnabledRaw() {
        return naturalTexturesEnabled;
    }

    public void setNaturalTexturesEnabled(boolean naturalTexturesEnabled) {
        this.naturalTexturesEnabled = naturalTexturesEnabled;
    }

    public boolean customSkyEnabled() {
        return Boolean.TRUE.equals(customSkyEnabled);
    }

    public Boolean customSkyEnabledRaw() {
        return customSkyEnabled;
    }

    public void setCustomSkyEnabled(boolean customSkyEnabled) {
        this.customSkyEnabled = customSkyEnabled;
    }

    public boolean customItemsEnabled() {
        return Boolean.TRUE.equals(customItemsEnabled);
    }

    public Boolean customItemsEnabledRaw() {
        return customItemsEnabled;
    }

    public void setCustomItemsEnabled(boolean customItemsEnabled) {
        this.customItemsEnabled = customItemsEnabled;
    }

    public boolean customEntityModelsEnabled() {
        return Boolean.TRUE.equals(customEntityModelsEnabled);
    }

    public Boolean customEntityModelsEnabledRaw() {
        return customEntityModelsEnabled;
    }

    public void setCustomEntityModelsEnabled(boolean customEntityModelsEnabled) {
        this.customEntityModelsEnabled = customEntityModelsEnabled;
    }

    public boolean customGuiEnabled() {
        return Boolean.TRUE.equals(customGuiEnabled);
    }

    public Boolean customGuiEnabledRaw() {
        return customGuiEnabled;
    }

    public void setCustomGuiEnabled(boolean customGuiEnabled) {
        this.customGuiEnabled = customGuiEnabled;
    }

    public TimeControlMode timeControlMode() {
        return timeControlMode;
    }

    public void setTimeControlMode(TimeControlMode timeControlMode) {
        this.timeControlMode = timeControlMode;
    }

    public AutosaveInterval autosaveInterval() {
        return autosaveInterval;
    }

    public void setAutosaveInterval(AutosaveInterval autosaveInterval) {
        this.autosaveInterval = autosaveInterval;
    }

    public ScreenshotSize screenshotSize() {
        return screenshotSize;
    }

    public void setScreenshotSize(ScreenshotSize screenshotSize) {
        this.screenshotSize = screenshotSize;
    }
}
