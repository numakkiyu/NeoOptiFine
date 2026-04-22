package com.neooptifine.fabric;

import com.neooptifine.config.NeoOptiFineConfig;
import com.neooptifine.fabric.cape.OptiFineCapeManager;
import com.neooptifine.fabric.config.NeoOptiFineClientConfigStore;
import com.neooptifine.fabric.debug.NeoDebugOverlay;
import com.neooptifine.fabric.quality.NeoAntialiasingController;
import com.neooptifine.fabric.dynamiclights.NeoDynamicLightsRuntime;
import com.neooptifine.fabric.quality.NeoNaturalTextures;
import com.neooptifine.fabric.quality.NeoQualityService;
import com.neooptifine.fabric.particles.NeoVoidParticlesRuntime;
import com.neooptifine.fabric.quality.NeoTextureQualityController;
import com.neooptifine.fabric.ui.ClassicOptionCatalog;
import com.neooptifine.fabric.zoom.NeoZoomController;
import net.minecraft.client.Options;
import net.fabricmc.loader.api.FabricLoader;

public final class NeoOptiFineClientState {
    private static final NeoOptiFineClientConfigStore CONFIG_STORE = new NeoOptiFineClientConfigStore(
        FabricLoader.getInstance().getConfigDir().resolve("neooptifine.json")
    );
    private static final NeoDebugOverlay DEBUG_OVERLAY = new NeoDebugOverlay();
    private static final OptiFineCapeManager CAPE_MANAGER = new OptiFineCapeManager();
    private static final NeoZoomController ZOOM_CONTROLLER = new NeoZoomController();
    private static final NeoDynamicLightsRuntime DYNAMIC_LIGHTS = new NeoDynamicLightsRuntime();
    private static final NeoVoidParticlesRuntime VOID_PARTICLES = new NeoVoidParticlesRuntime();
    private static final NeoAntialiasingController ANTIALIASING = new NeoAntialiasingController();
    private static final NeoTextureQualityController TEXTURE_QUALITY = new NeoTextureQualityController();
    private static final NeoNaturalTextures NATURAL_TEXTURES = new NeoNaturalTextures();
    private static final NeoQualityService QUALITY_SERVICE = new NeoQualityService();
    private static ClassicOptionCatalog OPTION_CATALOG;
    private static Options OPTION_CATALOG_OPTIONS;

    private NeoOptiFineClientState() {
    }

    public static NeoOptiFineConfig config() {
        return CONFIG_STORE.config();
    }

    public static void saveConfig() {
        CONFIG_STORE.save();
    }

    public static NeoDebugOverlay debugOverlay() {
        return DEBUG_OVERLAY;
    }

    public static OptiFineCapeManager capeManager() {
        return CAPE_MANAGER;
    }

    public static NeoZoomController zoomController() {
        return ZOOM_CONTROLLER;
    }

    public static NeoDynamicLightsRuntime dynamicLights() {
        return DYNAMIC_LIGHTS;
    }

    public static NeoVoidParticlesRuntime voidParticles() {
        return VOID_PARTICLES;
    }

    public static NeoTextureQualityController textureQuality() {
        return TEXTURE_QUALITY;
    }

    public static NeoAntialiasingController antialiasing() {
        return ANTIALIASING;
    }

    public static NeoNaturalTextures naturalTextures() {
        return NATURAL_TEXTURES;
    }

    public static NeoQualityService qualityService() {
        return QUALITY_SERVICE;
    }

    public static ClassicOptionCatalog optionCatalog(Options options) {
        if (OPTION_CATALOG == null || OPTION_CATALOG_OPTIONS != options) {
            OPTION_CATALOG = new ClassicOptionCatalog(options);
            OPTION_CATALOG_OPTIONS = options;
        }

        return OPTION_CATALOG;
    }
}
