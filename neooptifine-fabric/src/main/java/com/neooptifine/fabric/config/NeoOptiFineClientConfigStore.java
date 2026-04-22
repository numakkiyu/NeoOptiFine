package com.neooptifine.fabric.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.neooptifine.config.NeoOptiFineConfig;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NeoOptiFineClientConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path path;
    private NeoOptiFineConfig config;

    public NeoOptiFineClientConfigStore(Path path) {
        this.path = path;
        this.config = load();
    }

    public NeoOptiFineConfig config() {
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException exception) {
            System.getLogger("neooptifine").log(System.Logger.Level.WARNING, "Unable to save NeoOptiFine config.", exception);
        }
    }

    private NeoOptiFineConfig load() {
        if (!Files.exists(path)) {
            NeoOptiFineConfig defaults = new NeoOptiFineConfig();
            config = defaults;
            save();
            return defaults;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            NeoOptiFineConfig loaded = GSON.fromJson(reader, NeoOptiFineConfig.class);
            return sanitize(loaded == null ? new NeoOptiFineConfig() : loaded);
        } catch (IOException exception) {
            System.getLogger("neooptifine").log(System.Logger.Level.WARNING, "Unable to load NeoOptiFine config.", exception);
            return new NeoOptiFineConfig();
        }
    }

    private static NeoOptiFineConfig sanitize(NeoOptiFineConfig loaded) {
        NeoOptiFineConfig defaults = new NeoOptiFineConfig();
        if (loaded.activeVersionLine() == null) {
            loaded.setActiveVersionLine(defaults.activeVersionLine());
        }
        if (loaded.dynamicLightsMode() == null) {
            loaded.setDynamicLightsMode(defaults.dynamicLightsMode());
        }
        if (loaded.heldItemTooltipsEnabledRaw() == null) {
            loaded.setHeldItemTooltipsEnabled(defaults.heldItemTooltipsEnabled());
        }
        if (loaded.mipmapSamplingMode() == null) {
            loaded.setMipmapSamplingMode(defaults.mipmapSamplingMode());
        }
        if (loaded.antialiasingMode() == null) {
            loaded.setAntialiasingMode(defaults.antialiasingMode());
        }
        if (loaded.emissiveTexturesEnabledRaw() == null) {
            loaded.setEmissiveTexturesEnabled(defaults.emissiveTexturesEnabled());
        }
        if (loaded.randomEntitiesEnabledRaw() == null) {
            loaded.setRandomEntitiesEnabled(defaults.randomEntitiesEnabled());
        }
        if (loaded.betterGrassMode() == null) {
            loaded.setBetterGrassMode(defaults.betterGrassMode());
        }
        if (loaded.betterSnowEnabledRaw() == null) {
            loaded.setBetterSnowEnabled(defaults.betterSnowEnabled());
        }
        if (loaded.customFontsEnabledRaw() == null) {
            loaded.setCustomFontsEnabled(defaults.customFontsEnabled());
        }
        if (loaded.customColorsEnabledRaw() == null) {
            loaded.setCustomColorsEnabled(defaults.customColorsEnabled());
        }
        if (loaded.connectedTexturesMode() == null) {
            loaded.setConnectedTexturesMode(defaults.connectedTexturesMode());
        }
        if (loaded.naturalTexturesEnabledRaw() == null) {
            loaded.setNaturalTexturesEnabled(defaults.naturalTexturesEnabled());
        }
        if (loaded.customSkyEnabledRaw() == null) {
            loaded.setCustomSkyEnabled(defaults.customSkyEnabled());
        }
        if (loaded.customItemsEnabledRaw() == null) {
            loaded.setCustomItemsEnabled(defaults.customItemsEnabled());
        }
        loaded.setCustomEntityModelsEnabled(false);
        if (loaded.customGuiEnabledRaw() == null) {
            loaded.setCustomGuiEnabled(defaults.customGuiEnabled());
        }
        if (loaded.timeControlMode() == null) {
            loaded.setTimeControlMode(defaults.timeControlMode());
        }
        if (loaded.autosaveInterval() == null) {
            loaded.setAutosaveInterval(defaults.autosaveInterval());
        }
        if (loaded.screenshotSize() == null) {
            loaded.setScreenshotSize(defaults.screenshotSize());
        }
        if (loaded.anisotropicFilteringLevel() <= 0) {
            loaded.setAnisotropicFilteringLevel(defaults.anisotropicFilteringLevel());
        }
        if (!Double.isFinite(loaded.smoothLightingLevel())) {
            loaded.setSmoothLightingLevel(defaults.smoothLightingLevel());
        } else {
            loaded.setSmoothLightingLevel(Math.max(0.0D, Math.min(1.0D, loaded.smoothLightingLevel())));
        }
        return loaded;
    }
}
