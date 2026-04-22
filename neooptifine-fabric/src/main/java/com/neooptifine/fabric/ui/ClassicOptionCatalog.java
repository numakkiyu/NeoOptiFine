package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.NeoAutosaveController;
import com.neooptifine.fabric.compat.IrisCompat;
import com.neooptifine.fabric.compat.SodiumCompat;
import com.neooptifine.fabric.compat.SodiumCompat.GraphicsQualityValue;
import com.neooptifine.fabric.compat.SodiumExtraCompat;
import com.neooptifine.config.AutosaveInterval;
import com.neooptifine.fabric.mixin.client.LightTextureAccessor;
import com.neooptifine.config.MipmapSamplingMode;
import com.neooptifine.config.ScreenshotSize;
import com.neooptifine.config.TimeControlMode;
import com.neooptifine.dynamiclights.DynamicLightsMode;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.mapping.ClassicOptionController;
import com.neooptifine.mapping.ConfigMapper;
import com.neooptifine.mapping.InMemoryConfigMapper;
import com.neooptifine.mapping.OptionMapping;
import com.neooptifine.quality.AntialiasingMode;
import com.neooptifine.quality.BetterGrassMode;
import com.neooptifine.quality.ConnectedTexturesMode;
import com.neooptifine.ui.ClassicMenuId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.network.chat.Component;

public final class ClassicOptionCatalog {
    static final int AUTO_FRAMERATE_LIMIT = -1;
    private static final int SODIUM_FRAMERATE_STEP = 10;
    private static final String BACKEND_MINECRAFT = "minecraft";
    private static final String BACKEND_NEO = "neooptifine";
    private static final String BACKEND_IRIS = "iris";
    private static final String BACKEND_SODIUM = "sodium";
    private static final String BACKEND_SODIUM_EXTRA = "sodium-extra";
    private static final String BACKEND_DYNAMIC_LIGHTS = "neooptifine-dynamiclights";
    private static final GraphicsStatus[] GRAPHICS_STATUS_VALUES = GraphicsStatus.values();
    private static final int[] GUI_SCALE_VALUES = {
        Options.AUTO_GUI_SCALE,
        1,
        2,
        3,
        4
    };
    private static final int[] FOG_MODE_VALUES = {0, 8, 16};
    private static final int[] BIOME_BLEND_VALUES = {0, 1, 2, 3, 7};
    private static final int[] CLOUD_HEIGHT_VALUES = {0, 32, 64, 96, 128, 160, 192, 224, 256};
    private static final List<MipmapSamplingMode> MIPMAP_SAMPLING_VALUES = List.of(MipmapSamplingMode.values());
    private static final List<Integer> ANISOTROPIC_FILTERING_VALUES = List.of(1, 2, 4, 8, 16);
    private static final List<AntialiasingMode> ANTIALIASING_VALUES = List.of(AntialiasingMode.values());
    private static final List<Integer> FRAMERATE_VALUES = buildFramerateValues();
    private static final String[] REDSTONE_PARTICLE_KEYS = {
        "minecraft:dust",
        "minecraft:dust_color_transition"
    };
    private static final String[] FLAME_PARTICLE_KEYS = {
        "minecraft:flame",
        "minecraft:small_flame",
        "minecraft:soul_fire_flame"
    };
    private static final String[] POTION_PARTICLE_KEYS = {
        "minecraft:effect",
        "minecraft:entity_effect",
        "minecraft:instant_effect",
        "minecraft:ambient_entity_effect"
    };
    private static final String[] FIREWORK_PARTICLE_KEYS = {
        "minecraft:firework",
        "minecraft:flash"
    };
    private static final String[] EXPLOSION_PARTICLE_KEYS = {
        "minecraft:explosion",
        "minecraft:explosion_emitter",
        "minecraft:poof"
    };
    private static final String[] SMOKE_PARTICLE_KEYS = {
        "minecraft:smoke",
        "minecraft:large_smoke",
        "minecraft:white_smoke",
        "minecraft:campfire_cosy_smoke",
        "minecraft:campfire_signal_smoke"
    };
    private static final String[] WATER_PARTICLE_KEYS = {
        "minecraft:splash",
        "minecraft:bubble",
        "minecraft:bubble_pop",
        "minecraft:bubble_column_up",
        "minecraft:current_down",
        "minecraft:underwater",
        "minecraft:fishing"
    };
    private static final String[] PORTAL_PARTICLE_KEYS = {
        "minecraft:portal",
        "minecraft:reverse_portal"
    };
    private static final String[] DRIP_PARTICLE_KEYS = {
        "minecraft:dripping_water",
        "minecraft:falling_water",
        "minecraft:dripping_dripstone_water",
        "minecraft:falling_dripstone_water",
        "minecraft:dripping_lava",
        "minecraft:falling_lava",
        "minecraft:dripping_dripstone_lava",
        "minecraft:falling_dripstone_lava"
    };

    private final Options options;
    private final ConfigMapper mapper = new InMemoryConfigMapper();
    private final List<ClassicOptionSpec<?>> videoOptions;
    private final Map<ClassicMenuId, List<ClassicOptionSpec<?>>> menuOptions = new EnumMap<>(ClassicMenuId.class);

    public ClassicOptionCatalog(Options options) {
        this.options = options;
        this.videoOptions = List.copyOf(buildVideoOptions());
        menuOptions.put(ClassicMenuId.SHADERS, List.copyOf(buildShaderOptions()));
        menuOptions.put(ClassicMenuId.DETAILS, List.copyOf(buildDetailsOptions()));
        menuOptions.put(ClassicMenuId.QUALITY, List.copyOf(buildQualityOptions()));
        menuOptions.put(ClassicMenuId.PERFORMANCE, List.copyOf(buildPerformanceOptions()));
        menuOptions.put(ClassicMenuId.ANIMATIONS, List.copyOf(buildAnimationOptions()));
        menuOptions.put(ClassicMenuId.OTHER, List.copyOf(buildOtherOptions()));
    }

    public List<ClassicOptionSpec<?>> videoOptions() {
        return videoOptions;
    }

    public List<ClassicOptionSpec<?>> menuOptions(ClassicMenuId menuId) {
        return menuOptions.getOrDefault(menuId, List.of());
    }

    public ConfigMapper mapper() {
        return mapper;
    }

    public void setAllAnimations(boolean enabled) {
        mapper.write("water_animations", enabled);
        mapper.write("lava_animations", enabled);
        mapper.write("fire_animations", enabled);
        mapper.write("portal_animations", enabled);
        mapper.write("redstone_animations", enabled);
        mapper.write("flame_animations", enabled);
        mapper.write("void_particles", enabled);
        mapper.write("block_animations", enabled);
        mapper.write("rain_splash", enabled);
        mapper.write("potion_particles", enabled);
        mapper.write("firework_particles", enabled);
        mapper.write("explosion_animations", enabled);
        mapper.write("smoke_animations", enabled);
        mapper.write("water_particles", enabled);
        mapper.write("portal_particles", enabled);
        mapper.write("water_lava_drips", enabled);
        mapper.write("animated_textures", enabled);
        mapper.write("particles_animation", enabled ? ParticleStatus.ALL : ParticleStatus.MINIMAL);
    }

    public void resetVideoSettings() {
        options.graphicsMode().set(GraphicsStatus.FANCY);
        options.renderDistance().set(12);
        options.simulationDistance().set(12);
        options.ambientOcclusion().set(true);
        options.framerateLimit().set(Options.UNLIMITED_FRAMERATE_CUTOFF);
        options.enableVsync().set(false);
        options.fovEffectScale().set(1.0D);
        options.bobView().set(true);
        options.guiScale().set(4);
        options.entityShadows().set(true);
        options.gamma().set(1.0D);
        options.attackIndicator().set(AttackIndicatorStatus.CROSSHAIR);
        options.showAutosaveIndicator().set(true);
        options.particles().set(ParticleStatus.ALL);
        options.screenEffectScale().set(1.0D);
        options.fullscreen().set(false);
        options.save();

        NeoOptiFineClientState.config().setCapeEnabled(true);
        NeoOptiFineClientState.config().setHeldItemTooltipsEnabled(true);
        NeoOptiFineClientState.config().setVoidParticlesEnabled(true);
        NeoOptiFineClientState.config().setShowFpsEnabled(false);
        NeoOptiFineClientState.config().setLagometerEnabled(false);
        NeoOptiFineClientState.config().setDynamicLightsMode(DynamicLightsMode.OFF);
        NeoOptiFineClientState.config().setSmoothLightingLevel(1.0D);
        NeoOptiFineClientState.config().setMipmapSamplingMode(MipmapSamplingMode.DEFAULT);
        NeoOptiFineClientState.config().setAnisotropicFilteringLevel(1);
        NeoOptiFineClientState.config().setAntialiasingMode(AntialiasingMode.OFF);
        NeoOptiFineClientState.config().setEmissiveTexturesEnabled(true);
        NeoOptiFineClientState.config().setRandomEntitiesEnabled(false);
        NeoOptiFineClientState.config().setBetterGrassMode(BetterGrassMode.OFF);
        NeoOptiFineClientState.config().setBetterSnowEnabled(false);
        NeoOptiFineClientState.config().setCustomFontsEnabled(true);
        NeoOptiFineClientState.config().setCustomColorsEnabled(true);
        NeoOptiFineClientState.config().setConnectedTexturesMode(ConnectedTexturesMode.FANCY);
        NeoOptiFineClientState.config().setNaturalTexturesEnabled(false);
        NeoOptiFineClientState.config().setCustomSkyEnabled(true);
        NeoOptiFineClientState.config().setCustomItemsEnabled(true);
        NeoOptiFineClientState.config().setCustomEntityModelsEnabled(false);
        NeoOptiFineClientState.config().setCustomGuiEnabled(true);
        NeoOptiFineClientState.config().setTimeControlMode(TimeControlMode.DEFAULT);
        NeoOptiFineClientState.config().setAutosaveInterval(AutosaveInterval.SIX_MINUTES);
        NeoOptiFineClientState.config().setScreenshotSize(ScreenshotSize.DEFAULT);
        NeoOptiFineClientState.saveConfig();
        NeoOptiFineClientState.qualityService().syncRoutesFromConfig();
        NeoAutosaveController.syncIntegratedServerInterval();

        if (SodiumCompat.isAvailable()) {
            SodiumCompat.setGraphicsQuality("quality", "leavesQuality", GraphicsQualityValue.DEFAULT);
            SodiumCompat.setGraphicsQuality("quality", "weatherQuality", GraphicsQualityValue.DEFAULT);
        }

        if (SodiumExtraCompat.isAvailable()) {
            SodiumExtraCompat.setInt("extraSettings", "cloudHeight", 192);
            SodiumExtraCompat.setBoolean("detailSettings", "rainSnow", true);
            SodiumExtraCompat.setBoolean("detailSettings", "sky", true);
            SodiumExtraCompat.setBoolean("detailSettings", "stars", true);
            SodiumExtraCompat.setBoolean("detailSettings", "sunMoon", true);
            SodiumExtraCompat.setInt("renderSettings", "fogDistance", 16);
            SodiumExtraCompat.setInt("renderSettings", "fogStart", 80);
            SodiumExtraCompat.setBoolean("detailSettings", "biomeColors", true);
            SodiumExtraCompat.setBoolean("animationSettings", "water", true);
            SodiumExtraCompat.setBoolean("animationSettings", "lava", true);
            SodiumExtraCompat.setBoolean("animationSettings", "fire", true);
            SodiumExtraCompat.setBoolean("animationSettings", "portal", true);
            SodiumExtraCompat.setBoolean("animationSettings", "blockAnimations", true);
            SodiumExtraCompat.setBoolean("animationSettings", "animation", true);
            writeSodiumExtraMappedParticles(REDSTONE_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(FLAME_PARTICLE_KEYS, true);
            SodiumExtraCompat.setBoolean("particleSettings", "rainSplash", true);
            writeSodiumExtraMappedParticles(POTION_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(FIREWORK_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(EXPLOSION_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(SMOKE_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(WATER_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(PORTAL_PARTICLE_KEYS, true);
            writeSodiumExtraMappedParticles(DRIP_PARTICLE_KEYS, true);
            SodiumExtraCompat.setBoolean("extraSettings", "steadyDebugHud", false);
        }

        if (IrisCompat.isAvailable()) {
            IrisCompat.setShadersEnabled(false);
        }

        requestRendererReload(Minecraft.getInstance());
    }

    private List<ClassicOptionSpec<?>> buildVideoOptions() {
        List<ClassicOptionSpec<?>> specs = new ArrayList<>();
        specs.add(registerVanilla(option(
            "graphics_quality",
            NeoOptiFineLanguageKeys.OPTION_GRAPHICS_QUALITY,
            BACKEND_MINECRAFT,
            () -> options.graphicsMode().get(),
            ClassicOptionCatalog::saveAndRefreshGraphicsMode,
            ClassicOptionCatalog::nextGraphicsStatus,
            ClassicOptionValueFormatter::graphics,
            () -> BackendAvailability.AVAILABLE
        ), "options.graphicsMode"));
        specs.add(registerVanilla(sliderOption(
            "render_distance",
            NeoOptiFineLanguageKeys.OPTION_RENDER_DISTANCE,
            options.renderDistance(),
            value -> clampInt(value, 2, 32),
            ClassicOptionValueFormatter::renderDistance,
            ClassicSliderAdapters.rangedIntegers(2, 32)
        ), "options.renderDistance"));
        specs.add(registerNeo(option(
            "smooth_lighting",
            NeoOptiFineLanguageKeys.OPTION_SMOOTH_LIGHTING,
            BACKEND_NEO,
            () -> options.ambientOcclusion().get(),
            value -> saveSmoothLightingEnabled(options, value),
            current -> !current,
            ClassicOptionValueFormatter::onOff,
            () -> BackendAvailability.AVAILABLE
        ), "options.ambientOcclusion", "neooptifine.config.smoothLightingLevel"));
        specs.add(registerVanilla(sliderOption(
            "simulation_distance",
            NeoOptiFineLanguageKeys.OPTION_SIMULATION_DISTANCE,
            options.simulationDistance(),
            value -> clampInt(value, 5, 32),
            ClassicOptionValueFormatter::renderDistance,
            ClassicSliderAdapters.rangedIntegers(5, 32)
        ), "options.simulationDistance"));
        specs.add(registerNeo(sliderOption(
            "smooth_lighting_level",
            NeoOptiFineLanguageKeys.OPTION_SMOOTH_LIGHTING_LEVEL,
            () -> NeoOptiFineClientState.config().smoothLightingLevel(),
            value -> saveSmoothLightingLevel(options, value),
            value -> clampDouble(value, 0.0D, 1.0D),
            ClassicOptionValueFormatter::percent,
            () -> BackendAvailability.AVAILABLE,
            ClassicSliderAdapters.rangedDoubles(0.0D, 1.0D, 0.01D),
            BACKEND_NEO
        ), "options.ambientOcclusion", "neooptifine.config.smoothLightingLevel"));
        specs.add(registerVanilla(sliderOption(
            "max_framerate",
            NeoOptiFineLanguageKeys.OPTION_MAX_FRAMERATE,
            ClassicOptionCatalog::readFramerateLimitValue,
            ClassicOptionCatalog::saveFramerateLimitValue,
            ClassicOptionCatalog::cycleFramerateLimitValue,
            ClassicOptionValueFormatter::framerateLimit,
            () -> BackendAvailability.AVAILABLE,
            ClassicSliderAdapters.discreteIntegers(FRAMERATE_VALUES),
            BACKEND_MINECRAFT
        ), "options.framerateLimit", "options.enableVsync"));
        specs.add(registerVanilla(option(
            "gui_scale",
            NeoOptiFineLanguageKeys.OPTION_GUI_SCALE,
            BACKEND_MINECRAFT,
            () -> options.guiScale().get(),
            value -> {
                save(options, options.guiScale()::set, value);
                net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
                if (minecraft != null) {
                    minecraft.resizeDisplay();
                }
            },
            current -> cycleInt(current, GUI_SCALE_VALUES),
            ClassicOptionValueFormatter::guiScale,
            () -> BackendAvailability.AVAILABLE
        ), "options.guiScale"));
        specs.add(registerVanilla(option(
            "entity_shadows",
            NeoOptiFineLanguageKeys.OPTION_ENTITY_SHADOWS,
            options.entityShadows(),
            current -> !current,
            ClassicOptionValueFormatter::onOff
        ), "options.entityShadows"));
        specs.add(registerVanilla(sliderOption(
            "brightness",
            NeoOptiFineLanguageKeys.OPTION_BRIGHTNESS,
            () -> options.gamma().get(),
            value -> saveAndRefreshBrightness(options, value),
            value -> clampDouble(value, 0.0D, 1.0D),
            ClassicOptionValueFormatter::brightness,
            () -> BackendAvailability.AVAILABLE,
            ClassicSliderAdapters.rangedDoubles(0.0D, 1.0D, 0.01D),
            BACKEND_MINECRAFT
        ), "options.gamma"));
        specs.add(registerVanilla(option(
            "attack_indicator",
            NeoOptiFineLanguageKeys.OPTION_ATTACK_INDICATOR,
            options.attackIndicator(),
            ClassicOptionCatalog::nextAttackIndicator,
            ClassicOptionValueFormatter::attackIndicator
        ), "options.attackIndicator"));
        specs.add(register(option(
            "dynamic_lights",
            NeoOptiFineLanguageKeys.OPTION_DYNAMIC_LIGHTS,
            BACKEND_DYNAMIC_LIGHTS,
            () -> NeoOptiFineClientState.dynamicLights().mode(),
            value -> NeoOptiFineClientState.dynamicLights().setMode(value),
            DynamicLightsMode::next,
            ClassicOptionValueFormatter::dynamicLights,
            () -> NeoOptiFineClientState.dynamicLights().availability()
        ), List.of("neooptifine.dynamiclights.mode"), "NeoOptiFine embedded dynamic lights runtime."));
        specs.add(registerVanilla(option(
            "dynamic_fov",
            NeoOptiFineLanguageKeys.OPTION_DYNAMIC_FOV,
            BACKEND_MINECRAFT,
            () -> options.fovEffectScale().get() > 0.0D,
            value -> save(options, options.fovEffectScale()::set, value ? 1.0D : 0.0D),
            current -> !current,
            ClassicOptionValueFormatter::onOff,
            () -> BackendAvailability.AVAILABLE
        ), "options.fovEffectScale"));
        return specs;
    }

    private List<ClassicOptionSpec<?>> buildShaderOptions() {
        return List.of(
            registerIris(option(
                "shaders_enabled",
                NeoOptiFineLanguageKeys.OPTION_SHADERS,
                BACKEND_IRIS,
                IrisCompat::areShadersEnabled,
                IrisCompat::setShadersEnabled,
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                IrisCompat::availability
            ), "iris.config.shadersEnabled")
        );
    }

    private List<ClassicOptionSpec<?>> buildDetailsOptions() {
        return List.of(
            registerVanilla(option(
                "clouds",
                NeoOptiFineLanguageKeys.OPTION_CLOUDS,
                options.cloudStatus(),
                ClassicOptionCatalog::nextCloudStatus,
                ClassicOptionValueFormatter::clouds
            ), "options.cloudStatus"),
            registerSodiumExtra(sliderOption(
                "cloud_height",
                NeoOptiFineLanguageKeys.OPTION_CLOUD_HEIGHT,
                () -> SodiumExtraCompat.getInt("extraSettings", "cloudHeight", 192),
                value -> SodiumExtraCompat.setInt("extraSettings", "cloudHeight", value),
                value -> cycleInt(value, CLOUD_HEIGHT_VALUES),
                ClassicOptionValueFormatter::cloudHeight,
                () -> SodiumExtraCompat.availability(),
                ClassicSliderAdapters.discreteIntegers(toIntegerList(CLOUD_HEIGHT_VALUES)),
                BACKEND_SODIUM_EXTRA
            ), "extraSettings.cloudHeight"),
            registerSodium(option(
                "trees",
                NeoOptiFineLanguageKeys.OPTION_TREES,
                BACKEND_SODIUM,
                () -> SodiumCompat.getGraphicsQuality("quality", "leavesQuality", GraphicsQualityValue.DEFAULT),
                ClassicOptionCatalog::saveAndRefreshLeavesQuality,
                GraphicsQualityValue::next,
                ClassicOptionValueFormatter::sodiumGraphicsQuality,
                SodiumCompat::availability
            ), "quality.leavesQuality"),
            register(option(
                "rain_snow",
                NeoOptiFineLanguageKeys.OPTION_RAIN_SNOW,
                BACKEND_NEO,
                ClassicOptionCatalog::readRainSnowMode,
                ClassicOptionCatalog::saveAndRefreshRainSnowMode,
                ClassicWeatherMode::next,
                ClassicOptionValueFormatter::weatherMode,
                ClassicOptionCatalog::rainSnowAvailability
            ), List.of("quality.weatherQuality", "detailSettings.rainSnow"), "Neo facade bridge for classic rain and snow quality semantics."),
            registerSodiumExtra(option(
                "sky",
                NeoOptiFineLanguageKeys.OPTION_SKY,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("detailSettings", "sky", true),
                value -> SodiumExtraCompat.setBoolean("detailSettings", "sky", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.sky")
            ), "detailSettings.sky"),
            registerSodiumExtra(option(
                "stars",
                NeoOptiFineLanguageKeys.OPTION_STARS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("detailSettings", "stars", true),
                value -> SodiumExtraCompat.setBoolean("detailSettings", "stars", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.stars")
            ), "detailSettings.stars"),
            registerSodiumExtra(option(
                "sun_moon",
                NeoOptiFineLanguageKeys.OPTION_SUN_MOON,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("detailSettings", "sunMoon", true),
                value -> SodiumExtraCompat.setBoolean("detailSettings", "sunMoon", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.sun_moon")
            ), "detailSettings.sunMoon"),
            registerNeo(option(
                "show_capes",
                NeoOptiFineLanguageKeys.OPTION_SHOW_CAPES,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().capeEnabled(),
                value -> {
                    NeoOptiFineClientState.config().setCapeEnabled(value);
                    NeoOptiFineClientState.saveConfig();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.capeEnabled"),
            registerSodiumExtra(option(
                "fog",
                NeoOptiFineLanguageKeys.OPTION_FOG,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getInt("renderSettings", "fogDistance", 0),
                value -> SodiumExtraCompat.setInt("renderSettings", "fogDistance", value),
                value -> cycleInt(value, FOG_MODE_VALUES),
                ClassicOptionValueFormatter::fogDistance,
                () -> SodiumExtraCompat.availability("mixin.fog")
            ), "renderSettings.fogDistance"),
            registerSodiumExtra(sliderOption(
                "fog_start",
                NeoOptiFineLanguageKeys.OPTION_FOG_START,
                () -> SodiumExtraCompat.getInt("renderSettings", "fogStart", 80),
                value -> SodiumExtraCompat.setInt("renderSettings", "fogStart", value),
                value -> clampInt(value, 0, 100),
                ClassicOptionValueFormatter::fogStart,
                () -> SodiumExtraCompat.availability("mixin.fog_falloff"),
                ClassicSliderAdapters.rangedIntegers(0, 100),
                BACKEND_SODIUM_EXTRA
            ), "renderSettings.fogStart"),
            registerVanilla(option(
                "view_bobbing",
                NeoOptiFineLanguageKeys.OPTION_VIEW_BOBBING,
                options.bobView(),
                current -> !current,
                ClassicOptionValueFormatter::onOff
            ), "options.bobView"),
            registerNeo(option(
                "held_item_tooltips",
                NeoOptiFineLanguageKeys.OPTION_HELD_ITEM_TOOLTIPS,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().heldItemTooltipsEnabled(),
                value -> {
                    NeoOptiFineClientState.config().setHeldItemTooltipsEnabled(value);
                    NeoOptiFineClientState.saveConfig();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.heldItemTooltipsEnabled"),
            registerVanilla(option(
                "autosave_indicator",
                NeoOptiFineLanguageKeys.OPTION_AUTOSAVE_INDICATOR,
                options.showAutosaveIndicator(),
                current -> !current,
                ClassicOptionValueFormatter::onOff
            ), "options.showAutosaveIndicator"),
            registerSodiumExtra(option(
                "swamp_colors",
                NeoOptiFineLanguageKeys.OPTION_SWAMP_COLORS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("detailSettings", "biomeColors", true),
                value -> SodiumExtraCompat.setBoolean("detailSettings", "biomeColors", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.biome_colors")
            ), "detailSettings.biomeColors"),
            registerSodium(option(
                "vignette",
                NeoOptiFineLanguageKeys.OPTION_VIGNETTE,
                BACKEND_SODIUM,
                () -> SodiumCompat.getBoolean("quality", "enableVignette", true),
                value -> SodiumCompat.setBoolean("quality", "enableVignette", value),
                current -> !current,
                ClassicOptionValueFormatter::defaultOrOff,
                SodiumCompat::availability
            ), "quality.enableVignette"),
            registerUnavailable(readOnlyValueOption(
                "alternate_blocks",
                NeoOptiFineLanguageKeys.OPTION_ALTERNATE_BLOCKS,
                NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE
            ), "Alternate blocks remains exposed as a reserved classic quality/detail slot."),
            registerVanilla(sliderOption(
                "entity_distance",
                NeoOptiFineLanguageKeys.OPTION_ENTITY_DISTANCE,
                options.entityDistanceScaling(),
                value -> clampDouble(value, 0.5D, 5.0D),
                ClassicOptionValueFormatter::percent,
                ClassicSliderAdapters.rangedDoubles(0.5D, 5.0D, 0.25D)
            ), "options.entityDistanceScaling"),
            registerVanilla(sliderOption(
                "biome_blend_detail",
                NeoOptiFineLanguageKeys.OPTION_BIOME_BLEND,
                options.biomeBlendRadius(),
                value -> cycleInt(value, BIOME_BLEND_VALUES),
                ClassicOptionValueFormatter::biomeBlend,
                ClassicSliderAdapters.discreteIntegers(toIntegerList(BIOME_BLEND_VALUES))
            ), "options.biomeBlendRadius")
        );
    }

    private List<ClassicOptionSpec<?>> buildQualityOptions() {
        return List.of(
            registerVanilla(sliderOption(
                "mipmap_levels",
                NeoOptiFineLanguageKeys.OPTION_MIPMAP_LEVELS,
                options.mipmapLevels(),
                value -> clampInt(value, 0, 4),
                ClassicOptionValueFormatter::number,
                ClassicSliderAdapters.rangedIntegers(0, 4)
            ), "options.mipmapLevels"),
            registerNeo(sliderOption(
                "mipmap_type",
                NeoOptiFineLanguageKeys.OPTION_MIPMAP_TYPE,
                () -> NeoOptiFineClientState.config().mipmapSamplingMode(),
                value -> {
                    NeoOptiFineClientState.config().setMipmapSamplingMode(value);
                    NeoOptiFineClientState.saveConfig();
                },
                MipmapSamplingMode::next,
                ClassicOptionValueFormatter::mipmapSamplingMode,
                () -> BackendAvailability.AVAILABLE,
                ClassicSliderAdapters.discreteValues(MIPMAP_SAMPLING_VALUES),
                BACKEND_NEO
            ), "neooptifine.config.mipmapSamplingMode"),
            registerNeo(sliderOption(
                "anisotropic_filtering",
                NeoOptiFineLanguageKeys.OPTION_ANISOTROPIC_FILTERING,
                () -> NeoOptiFineClientState.textureQuality().anisotropicFilteringLevel(),
                value -> NeoOptiFineClientState.textureQuality().setAnisotropicFilteringLevel(value),
                current -> NeoOptiFineClientState.textureQuality().nextAnisotropicFilteringLevel(current),
                ClassicOptionValueFormatter::anisotropicFiltering,
                () -> NeoOptiFineClientState.textureQuality().anisotropyAvailability(),
                ClassicSliderAdapters.discreteIntegers(ANISOTROPIC_FILTERING_VALUES),
                BACKEND_NEO
            ), "neooptifine.config.anisotropicFilteringLevel"),
            registerNeo(sliderOption(
                "antialiasing",
                NeoOptiFineLanguageKeys.OPTION_ANTIALIASING,
                () -> NeoOptiFineClientState.qualityService().antialiasingMode(),
                value -> NeoOptiFineClientState.qualityService().setAntialiasingMode(value),
                AntialiasingMode::next,
                ClassicOptionValueFormatter::antialiasingMode,
                () -> NeoOptiFineClientState.qualityService().antialiasingAvailability(),
                ClassicSliderAdapters.discreteValues(ANTIALIASING_VALUES),
                BACKEND_NEO
            ), "neooptifine.config.antialiasingMode"),
            register(option(
                "emissive_textures",
                NeoOptiFineLanguageKeys.OPTION_EMISSIVE_TEXTURES,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().emissiveTexturesEnabled(),
                value -> NeoOptiFineClientState.qualityService().setEmissiveTexturesEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().emissiveTexturesAvailability()
            ), List.of(
                "neooptifine.config.emissiveTexturesEnabled",
                "continuity.emissiveTextures"
            ), "Neo facade routes emissive textures through Continuity on the current 1.20.4 line."),
            registerUnavailable(
                readOnlyValueOption(
                    "random_entities",
                    NeoOptiFineLanguageKeys.OPTION_RANDOM_ENTITIES,
                    NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE
                ),
                "Random entities is intentionally unavailable because the ETF carrier was removed after a confirmed Sodium conflict and negative optimization path."
            ),
            register(option(
                "better_grass",
                NeoOptiFineLanguageKeys.OPTION_BETTER_GRASS,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().betterGrassMode(),
                value -> NeoOptiFineClientState.qualityService().setBetterGrassMode(value),
                BetterGrassMode::next,
                ClassicOptionValueFormatter::betterGrassMode,
                () -> NeoOptiFineClientState.qualityService().betterGrassAvailability()
            ), List.of(
                "neooptifine.config.betterGrassMode",
                "bettergrass.general.betterGrassMode"
            ), "Neo facade keeps classic better grass semantics and forwards them to BetterGrassify when that carrier is present."),
            register(option(
                "better_snow",
                NeoOptiFineLanguageKeys.OPTION_BETTER_SNOW,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().betterSnowEnabled(),
                value -> NeoOptiFineClientState.qualityService().setBetterSnowEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().betterSnowAvailability()
            ), List.of(
                "neooptifine.config.betterSnowEnabled",
                "bettergrass.betterSnow.betterSnowMode"
            ), "Neo facade keeps classic better snow semantics and forwards them to BetterGrassify when available."),
            registerNeo(option(
                "custom_fonts",
                NeoOptiFineLanguageKeys.OPTION_CUSTOM_FONTS,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().customFontsEnabled(),
                value -> NeoOptiFineClientState.qualityService().setCustomFontsEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().customFontsAvailability()
            ), "neooptifine.config.customFontsEnabled"),
            registerNeo(option(
                "custom_colors",
                NeoOptiFineLanguageKeys.OPTION_CUSTOM_COLORS,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().customColorsEnabled(),
                value -> NeoOptiFineClientState.qualityService().setCustomColorsEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().customColorsAvailability()
            ), "neooptifine.config.customColorsEnabled"),
            register(option(
                "connected_textures",
                NeoOptiFineLanguageKeys.OPTION_CONNECTED_TEXTURES,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().connectedTexturesMode(),
                value -> NeoOptiFineClientState.qualityService().setConnectedTexturesMode(value),
                ConnectedTexturesMode::next,
                ClassicOptionValueFormatter::connectedTexturesMode,
                () -> NeoOptiFineClientState.qualityService().connectedTexturesAvailability()
            ), List.of(
                "neooptifine.config.connectedTexturesMode",
                "continuity.connectedTextures"
            ), "Neo facade routes connected textures through Continuity; FAST and FANCY currently share one carrier path on 1.20.4."),
            registerNeo(option(
                "natural_textures",
                NeoOptiFineLanguageKeys.OPTION_NATURAL_TEXTURES,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().naturalTexturesEnabled(),
                value -> NeoOptiFineClientState.qualityService().setNaturalTexturesEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().naturalTexturesAvailability()
            ), "neooptifine.config.naturalTexturesEnabled"),
            register(option(
                "custom_sky",
                NeoOptiFineLanguageKeys.OPTION_CUSTOM_SKY,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().customSkyEnabled(),
                value -> NeoOptiFineClientState.qualityService().setCustomSkyEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().customSkyAvailability()
            ), List.of(
                "neooptifine.config.customSkyEnabled",
                "nuit.generalSettings.enable",
                "nuit_interop.interoperability"
            ), "Neo facade routes custom sky through Nuit plus Nuit Interop, including the legacy FabricSkyBoxes / FSB-Interop carrier path used on 1.20.4."),
            register(option(
                "custom_items",
                NeoOptiFineLanguageKeys.OPTION_CUSTOM_ITEMS,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().customItemsEnabled(),
                value -> NeoOptiFineClientState.qualityService().setCustomItemsEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().customItemsAvailability()
            ), List.of(
                "neooptifine.config.customItemsEnabled",
                "citresewn.enabled"
            ), "Neo facade keeps the classic custom items toggle and forwards it to CIT Resewn when present."),
            registerUnavailable(
                readOnlyValueOption(
                    "custom_entity_models",
                    NeoOptiFineLanguageKeys.OPTION_CUSTOM_ENTITY_MODELS,
                    NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE
                ),
                "Custom entity models is intentionally unavailable because the EMF plus ETF path was removed after a confirmed Sodium conflict and negative optimization path."
            ),
            registerNeo(option(
                "custom_gui",
                NeoOptiFineLanguageKeys.OPTION_CUSTOM_GUI,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.qualityService().customGuiEnabled(),
                value -> NeoOptiFineClientState.qualityService().setCustomGuiEnabled(value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> NeoOptiFineClientState.qualityService().customGuiAvailability()
            ), "neooptifine.config.customGuiEnabled"),
            registerVanilla(sliderOption(
                "quality_screen_effects",
                NeoOptiFineLanguageKeys.OPTION_SCREEN_EFFECTS,
                options.screenEffectScale(),
                value -> clampDouble(value, 0.0D, 1.0D),
                ClassicOptionValueFormatter::percent,
                ClassicSliderAdapters.rangedDoubles(0.0D, 1.0D, 0.01D)
            ), "options.screenEffectScale"),
            registerVanilla(sliderOption(
                "quality_dynamic_fov",
                NeoOptiFineLanguageKeys.OPTION_FOV_EFFECTS,
                options.fovEffectScale(),
                value -> clampDouble(value, 0.0D, 1.0D),
                ClassicOptionValueFormatter::percent,
                ClassicSliderAdapters.rangedDoubles(0.0D, 1.0D, 0.01D)
            ), "options.fovEffectScale")
        );
    }

    private List<ClassicOptionSpec<?>> buildPerformanceOptions() {
        return List.of(
            registerVanilla(option(
                "chunk_updates",
                NeoOptiFineLanguageKeys.OPTION_CHUNK_UPDATES,
                options.prioritizeChunkUpdates(),
                ClassicOptionCatalog::nextChunkUpdateMode,
                ClassicOptionValueFormatter::chunkUpdates
            ), "options.prioritizeChunkUpdates"),
            registerSodium(option(
                "smart_animations",
                NeoOptiFineLanguageKeys.OPTION_SMART_ANIMATIONS,
                BACKEND_SODIUM,
                () -> SodiumCompat.getBoolean("performance", "animateOnlyVisibleTextures", false),
                value -> SodiumCompat.setBoolean("performance", "animateOnlyVisibleTextures", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumCompat::availability
            ), "performance.animateOnlyVisibleTextures"),
            registerUnavailable(readOnlyValueOption("fast_render", NeoOptiFineLanguageKeys.OPTION_FAST_RENDER, NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE),
                 "Fast render remains visible as a legacy performance slot and is not bridged on the current Fabric version line."),
            registerUnavailable(readOnlyValueOption("smooth_fps", NeoOptiFineLanguageKeys.OPTION_SMOOTH_FPS, NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE),
                 "Smooth FPS remains visible as a legacy performance slot and is not bridged on the current Fabric version line."),
            registerUnavailable(readOnlyValueOption("smooth_world", NeoOptiFineLanguageKeys.OPTION_SMOOTH_WORLD, NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE),
                 "Smooth world remains visible as a legacy performance slot and is intentionally presented as unavailable on the current Fabric version line."),
            registerUnavailable(readOnlyValueOption("dynamic_updates", NeoOptiFineLanguageKeys.OPTION_DYNAMIC_UPDATES, NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE),
                 "Dynamic updates remains visible as a legacy performance slot and is not bridged on the current Fabric version line.")
        );
    }

    private List<ClassicOptionSpec<?>> buildAnimationOptions() {
        return List.of(
            registerSodiumExtra(option(
                "water_animations",
                NeoOptiFineLanguageKeys.OPTION_WATER_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("animationSettings", "water", true),
                value -> SodiumExtraCompat.setBoolean("animationSettings", "water", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.animation")
            ), "animationSettings.water"),
            registerSodiumExtra(option(
                "lava_animations",
                NeoOptiFineLanguageKeys.OPTION_LAVA_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("animationSettings", "lava", true),
                value -> SodiumExtraCompat.setBoolean("animationSettings", "lava", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.animation")
            ), "animationSettings.lava"),
            registerSodiumExtra(option(
                "fire_animations",
                NeoOptiFineLanguageKeys.OPTION_FIRE_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("animationSettings", "fire", true),
                value -> SodiumExtraCompat.setBoolean("animationSettings", "fire", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.animation")
            ), "animationSettings.fire"),
            registerSodiumExtra(option(
                "portal_animations",
                NeoOptiFineLanguageKeys.OPTION_PORTAL_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("animationSettings", "portal", true),
                value -> SodiumExtraCompat.setBoolean("animationSettings", "portal", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.animation")
            ), "animationSettings.portal"),
            registerSodiumExtra(option(
                "redstone_animations",
                NeoOptiFineLanguageKeys.OPTION_REDSTONE_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(REDSTONE_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(REDSTONE_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:dust", "particleSettings.otherMap.minecraft:dust_color_transition"),
            registerSodiumExtra(option(
                "flame_animations",
                NeoOptiFineLanguageKeys.OPTION_FLAME_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(FLAME_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(FLAME_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:flame", "particleSettings.otherMap.minecraft:small_flame", "particleSettings.otherMap.minecraft:soul_fire_flame"),
            registerNeo(option(
                "void_particles",
                NeoOptiFineLanguageKeys.OPTION_VOID_PARTICLES,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().voidParticlesEnabled(),
                value -> {
                    NeoOptiFineClientState.config().setVoidParticlesEnabled(value);
                    NeoOptiFineClientState.saveConfig();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.voidParticlesEnabled"),
            registerSodiumExtra(option(
                "rain_splash",
                NeoOptiFineLanguageKeys.OPTION_RAIN_SPLASH,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("particleSettings", "rainSplash", true),
                value -> SodiumExtraCompat.setBoolean("particleSettings", "rainSplash", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.rainSplash"),
            registerSodiumExtra(option(
                "potion_particles",
                NeoOptiFineLanguageKeys.OPTION_POTION_PARTICLES,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(POTION_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(POTION_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:effect", "particleSettings.otherMap.minecraft:entity_effect", "particleSettings.otherMap.minecraft:instant_effect", "particleSettings.otherMap.minecraft:ambient_entity_effect"),
            registerSodiumExtra(option(
                "block_animations",
                NeoOptiFineLanguageKeys.OPTION_TERRAIN_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("animationSettings", "blockAnimations", true),
                value -> SodiumExtraCompat.setBoolean("animationSettings", "blockAnimations", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.animation")
            ), "animationSettings.blockAnimations"),
            registerSodiumExtra(option(
                "firework_particles",
                NeoOptiFineLanguageKeys.OPTION_FIREWORK_PARTICLES,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(FIREWORK_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(FIREWORK_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:firework", "particleSettings.otherMap.minecraft:flash"),
            registerSodiumExtra(option(
                "explosion_animations",
                NeoOptiFineLanguageKeys.OPTION_EXPLOSION_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(EXPLOSION_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(EXPLOSION_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:explosion", "particleSettings.otherMap.minecraft:explosion_emitter", "particleSettings.otherMap.minecraft:poof"),
            registerSodiumExtra(option(
                "smoke_animations",
                NeoOptiFineLanguageKeys.OPTION_SMOKE_ANIMATIONS,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(SMOKE_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(SMOKE_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:smoke", "particleSettings.otherMap.minecraft:large_smoke", "particleSettings.otherMap.minecraft:white_smoke"),
            registerSodiumExtra(option(
                "water_particles",
                NeoOptiFineLanguageKeys.OPTION_WATER_PARTICLES,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(WATER_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(WATER_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:splash", "particleSettings.otherMap.minecraft:bubble"),
            registerSodiumExtra(option(
                "portal_particles",
                NeoOptiFineLanguageKeys.OPTION_PORTAL_PARTICLES,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(PORTAL_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(PORTAL_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:portal", "particleSettings.otherMap.minecraft:reverse_portal"),
            registerSodiumExtra(option(
                "water_lava_drips",
                NeoOptiFineLanguageKeys.OPTION_WATER_LAVA_DRIPS,
                BACKEND_SODIUM_EXTRA,
                () -> areMappedParticlesEnabled(DRIP_PARTICLE_KEYS),
                value -> writeSodiumExtraMappedParticles(DRIP_PARTICLE_KEYS, value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "particleSettings.otherMap.minecraft:dripping_water", "particleSettings.otherMap.minecraft:dripping_lava"),
            registerSodiumExtra(option(
                "animated_textures",
                NeoOptiFineLanguageKeys.OPTION_ANIMATED_TEXTURES,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("animationSettings", "animation", true),
                value -> SodiumExtraCompat.setBoolean("animationSettings", "animation", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                SodiumExtraCompat::availability
            ), "animationSettings.animation"),
            registerVanilla(option(
                "particles_animation",
                NeoOptiFineLanguageKeys.OPTION_PARTICLES,
                options.particles(),
                ClassicOptionCatalog::nextParticleStatus,
                ClassicOptionValueFormatter::particles
            ), "options.particles")
        );
    }

    private List<ClassicOptionSpec<?>> buildOtherOptions() {
        return List.of(
            registerSodiumExtra(option(
                "fast_debug_info",
                NeoOptiFineLanguageKeys.OPTION_FAST_DEBUG_INFO,
                BACKEND_SODIUM_EXTRA,
                () -> SodiumExtraCompat.getBoolean("extraSettings", "steadyDebugHud", false),
                value -> SodiumExtraCompat.setBoolean("extraSettings", "steadyDebugHud", value),
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> SodiumExtraCompat.availability("mixin.steady_debug_hud")
            ), "extraSettings.steadyDebugHud"),
            registerNeo(option(
                "lagometer",
                NeoOptiFineLanguageKeys.OPTION_LAGOMETER,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().lagometerEnabled(),
                value -> {
                    NeoOptiFineClientState.config().setLagometerEnabled(value);
                    NeoOptiFineClientState.saveConfig();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.lagometerEnabled"),
            registerNeo(option(
                "show_fps",
                NeoOptiFineLanguageKeys.OPTION_SHOW_FPS,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().showFpsEnabled(),
                value -> {
                    NeoOptiFineClientState.config().setShowFpsEnabled(value);
                    NeoOptiFineClientState.saveConfig();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.showFpsEnabled"),
            registerVanilla(option(
                "advanced_tooltips",
                NeoOptiFineLanguageKeys.OPTION_ADVANCED_TOOLTIPS,
                BACKEND_MINECRAFT,
                () -> options.advancedItemTooltips,
                value -> {
                    options.advancedItemTooltips = value;
                    options.save();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "options.advancedItemTooltips"),
            registerNeo(option(
                "weather",
                NeoOptiFineLanguageKeys.OPTION_WEATHER,
                BACKEND_NEO,
                ClassicOptionCatalog::isWeatherEnabled,
                ClassicOptionCatalog::saveWeatherEnabled,
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                ClassicOptionCatalog::rainSnowVisibilityAvailability
            ), "detailSettings.rainSnow"),
            registerNeo(option(
                "time",
                NeoOptiFineLanguageKeys.OPTION_TIME,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().timeControlMode(),
                ClassicOptionCatalog::saveTimeControlMode,
                TimeControlMode::next,
                ClassicOptionValueFormatter::timeControlMode,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.timeControlMode"),
            registerVanilla(option(
                "fullscreen",
                NeoOptiFineLanguageKeys.OPTION_FULLSCREEN,
                options.fullscreen(),
                current -> !current,
                ClassicOptionValueFormatter::onOff
            ), "options.fullscreen"),
            registerNeo(option(
                "autosave",
                NeoOptiFineLanguageKeys.OPTION_AUTOSAVE,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().autosaveInterval(),
                ClassicOptionCatalog::saveAutosaveInterval,
                AutosaveInterval::next,
                ClassicOptionValueFormatter::autosaveInterval,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.autosaveInterval", "integratedServer.ticksUntilAutosave"),
            registerNeo(option(
                "screenshot_size",
                NeoOptiFineLanguageKeys.OPTION_SCREENSHOT_SIZE,
                BACKEND_NEO,
                () -> NeoOptiFineClientState.config().screenshotSize(),
                ClassicOptionCatalog::saveScreenshotSize,
                ScreenshotSize::next,
                ClassicOptionValueFormatter::screenshotSize,
                () -> BackendAvailability.AVAILABLE
            ), "neooptifine.config.screenshotSize"),
            registerVanilla(option(
                "gl_errors",
                NeoOptiFineLanguageKeys.OPTION_GL_ERRORS,
                BACKEND_MINECRAFT,
                () -> options.glDebugVerbosity > 0,
                value -> {
                    options.glDebugVerbosity = value ? 1 : 0;
                    options.save();
                },
                current -> !current,
                ClassicOptionValueFormatter::onOff,
                () -> BackendAvailability.AVAILABLE
            ), "options.glDebugVerbosity"),
            registerVanilla(option(
                "telemetry",
                NeoOptiFineLanguageKeys.OPTION_TELEMETRY,
                options.telemetryOptInExtra(),
                current -> !current,
                ClassicOptionValueFormatter::onOff
            ), "options.telemetryOptInExtra")
        );
    }

    private <T> ClassicOptionSpec<T> registerVanilla(ClassicOptionSpec<T> spec, String... backendKeys) {
        return register(spec, backendKeys, "Vanilla GameOptions bridge.");
    }

    private <T> ClassicOptionSpec<T> registerNeo(ClassicOptionSpec<T> spec, String... backendKeys) {
        return register(spec, backendKeys, "NeoOptiFine runtime config bridge.");
    }

    private <T> ClassicOptionSpec<T> registerIris(ClassicOptionSpec<T> spec, String... backendKeys) {
        return register(spec, backendKeys, "Iris backend bridge.");
    }

    private <T> ClassicOptionSpec<T> registerSodiumExtra(ClassicOptionSpec<T> spec, String... backendKeys) {
        return register(spec, backendKeys, "Sodium Extra compatibility bridge.");
    }

    private <T> ClassicOptionSpec<T> registerSodium(ClassicOptionSpec<T> spec, String... backendKeys) {
        return register(spec, backendKeys, "Sodium backend bridge.");
    }

    private <T> ClassicOptionSpec<T> registerUnavailable(ClassicOptionSpec<T> spec, String note) {
        return register(spec, List.of(), note);
    }

    private <T> ClassicOptionSpec<T> register(ClassicOptionSpec<T> spec, String[] backendKeys, String note) {
        return register(spec, List.of(backendKeys), note);
    }

    private <T> ClassicOptionSpec<T> register(ClassicOptionSpec<T> spec, List<String> backendKeys, String note) {
        mapper.register(
            spec.controller(),
            new OptionMapping(spec.controller().optionId(), backendKeys, note)
        );
        return spec;
    }

    private <T> ClassicOptionSpec<T> option(
        String optionId,
        String labelKey,
        OptionInstance<T> optionInstance,
        UnaryOperator<T> cycleFunction,
        Function<T, Component> valueFormatter
    ) {
        return option(
            optionId,
            labelKey,
            BACKEND_MINECRAFT,
            optionInstance::get,
            value -> save(options, optionInstance, value),
            cycleFunction,
            valueFormatter,
            () -> BackendAvailability.AVAILABLE
        );
    }

    private <T> ClassicOptionSpec<T> sliderOption(
        String optionId,
        String labelKey,
        OptionInstance<T> optionInstance,
        UnaryOperator<T> cycleFunction,
        Function<T, Component> valueFormatter,
        ClassicSliderAdapter<T> sliderAdapter
    ) {
        return sliderOption(
            optionId,
            labelKey,
            optionInstance::get,
            value -> save(options, optionInstance, value),
            cycleFunction,
            valueFormatter,
            () -> BackendAvailability.AVAILABLE,
            sliderAdapter,
            BACKEND_MINECRAFT
        );
    }

    private <T> ClassicOptionSpec<T> option(
        String optionId,
        String labelKey,
        String backendName,
        Supplier<T> reader,
        Consumer<T> writer,
        UnaryOperator<T> cycleFunction,
        Function<T, Component> valueFormatter,
        Supplier<BackendAvailability> availabilitySupplier
    ) {
        return new ClassicOptionSpec<>(
            mapper,
            new ClassicOptionController<>(
                optionId,
                labelKey,
                backendName,
                reader,
                writer,
                cycleFunction,
                availabilitySupplier
            ),
            valueFormatter,
            null,
            ClassicOptionTooltips.resolve(optionId)
        );
    }

    private <T> ClassicOptionSpec<T> sliderOption(
        String optionId,
        String labelKey,
        Supplier<T> reader,
        Consumer<T> writer,
        UnaryOperator<T> cycleFunction,
        Function<T, Component> valueFormatter,
        Supplier<BackendAvailability> availabilitySupplier,
        ClassicSliderAdapter<T> sliderAdapter,
        String backendName
    ) {
        return new ClassicOptionSpec<>(
            mapper,
            new ClassicOptionController<>(
                optionId,
                labelKey,
                backendName,
                reader,
                writer,
                cycleFunction,
                availabilitySupplier
            ),
            valueFormatter,
            sliderAdapter,
            ClassicOptionTooltips.resolve(optionId)
        );
    }

    private <T> ClassicOptionSpec<T> readOnlySliderOption(
        String optionId,
        String labelKey,
        Supplier<T> reader,
        Function<T, Component> valueFormatter,
        ClassicSliderAdapter<T> sliderAdapter
    ) {
        return sliderOption(
            optionId,
            labelKey,
            reader,
            value -> {
            },
            UnaryOperator.identity(),
            valueFormatter,
            () -> BackendAvailability.UNAVAILABLE,
            sliderAdapter,
            BACKEND_NEO
        );
    }

    private ClassicOptionSpec<String> readOnlyValueOption(String optionId, String labelKey, String valueKey) {
        return new ClassicOptionSpec<>(
            mapper,
            new ClassicOptionController<>(
                optionId,
                labelKey,
                BACKEND_NEO,
                () -> valueKey,
                value -> {
                },
                UnaryOperator.identity(),
                () -> BackendAvailability.UNAVAILABLE
            ),
            ClassicOptionValueFormatter::translationKey,
            null,
            ClassicOptionTooltips.resolve(optionId)
        );
    }

    private ClassicOptionSpec<Boolean> readOnlyBooleanOption(String optionId, String labelKey, boolean value) {
        return new ClassicOptionSpec<>(
            mapper,
            new ClassicOptionController<>(
                optionId,
                labelKey,
                BACKEND_NEO,
                () -> value,
                ignored -> {
                },
                UnaryOperator.identity(),
                () -> BackendAvailability.UNAVAILABLE
            ),
            ClassicOptionValueFormatter::onOff,
            null,
            ClassicOptionTooltips.resolve(optionId)
        );
    }

    private <T> ClassicOptionSpec<T> readOnlyOption(
        String optionId,
        String labelKey,
        Supplier<T> reader,
        Function<T, Component> valueFormatter
    ) {
        return new ClassicOptionSpec<>(
            mapper,
            new ClassicOptionController<>(
                optionId,
                labelKey,
                BACKEND_NEO,
                reader,
                ignored -> {
                },
                UnaryOperator.identity(),
                () -> BackendAvailability.UNAVAILABLE
            ),
            valueFormatter,
            null,
            ClassicOptionTooltips.resolve(optionId)
        );
    }

    private static <T> void save(Options options, OptionInstance<T> optionInstance, T value) {
        optionInstance.set(value);
        options.save();
    }

    private static <T> void save(Options options, Consumer<T> setter, T value) {
        setter.accept(value);
        options.save();
    }

    private static void saveAndRefreshBrightness(Options options, double value) {
        options.gamma().set(value);
        options.save();

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.gameRenderer != null) {
            ((LightTextureAccessor) minecraft.gameRenderer.lightTexture()).neooptifine$setNeedsLightTextureUpdate(true);
            minecraft.gameRenderer.lightTexture().updateLightTexture(0.0F);
        }
    }

    private static void saveAndRefreshGraphicsMode(GraphicsStatus value) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return;
        }

        GraphicsStatus sanitizedValue = value;
        if (IrisCompat.areShadersEnabled() && sanitizedValue == GraphicsStatus.FABULOUS) {
            sanitizedValue = GraphicsStatus.FANCY;
        }

        minecraft.options.graphicsMode().set(sanitizedValue);
        minecraft.options.save();
        requestRendererReload(minecraft);
    }

    private static boolean areMappedParticlesEnabled(String... particleKeys) {
        if (!SodiumExtraCompat.isAvailable()) {
            return false;
        }

        for (String particleKey : particleKeys) {
            if (!SodiumExtraCompat.getMapBoolean("particleSettings", "otherMap", particleKey, true)) {
                return false;
            }
        }

        return true;
    }

    private static void writeSodiumExtraMappedParticles(String[] particleKeys, boolean enabled) {
        for (String particleKey : particleKeys) {
            SodiumExtraCompat.setMapBoolean("particleSettings", "otherMap", particleKey, enabled);
        }
    }

    private static void saveAndRefreshLeavesQuality(GraphicsQualityValue value) {
        SodiumCompat.setGraphicsQuality("quality", "leavesQuality", value);
        requestRendererReload(Minecraft.getInstance());
    }

    private static void saveSmoothLightingEnabled(Options options, boolean enabled) {
        if (options == null) {
            return;
        }

        if (enabled && NeoOptiFineClientState.config().smoothLightingLevel() <= 0.0D) {
            NeoOptiFineClientState.config().setSmoothLightingLevel(1.0D);
        }

        options.ambientOcclusion().set(enabled);
        options.save();
        NeoOptiFineClientState.saveConfig();
        requestRendererReload(Minecraft.getInstance());
    }

    private static void saveSmoothLightingLevel(Options options, double value) {
        if (options == null) {
            return;
        }

        double sanitizedValue = clampDouble(value, 0.0D, 1.0D);
        NeoOptiFineClientState.config().setSmoothLightingLevel(sanitizedValue);
        options.ambientOcclusion().set(sanitizedValue > 0.0D);
        options.save();
        NeoOptiFineClientState.saveConfig();
        requestRendererReload(Minecraft.getInstance());
    }

    private static ClassicWeatherMode readRainSnowMode() {
        if (!SodiumExtraCompat.getBoolean("detailSettings", "rainSnow", true)) {
            return ClassicWeatherMode.OFF;
        }

        return ClassicWeatherMode.fromGraphicsQualityValue(
            SodiumCompat.getGraphicsQuality("quality", "weatherQuality", GraphicsQualityValue.DEFAULT)
        );
    }

    private static void saveAndRefreshRainSnowMode(ClassicWeatherMode value) {
        if (value == null) {
            return;
        }

        SodiumExtraCompat.setBoolean("detailSettings", "rainSnow", value.isEnabled());
        if (value.isEnabled()) {
            SodiumCompat.setGraphicsQuality("quality", "weatherQuality", value.toGraphicsQualityValue());
        }

        requestRendererReload(Minecraft.getInstance());
    }

    private static boolean isWeatherEnabled() {
        return readRainSnowMode().isEnabled();
    }

    private static void saveWeatherEnabled(boolean enabled) {
        if (enabled) {
            SodiumExtraCompat.setBoolean("detailSettings", "rainSnow", true);
        } else {
            SodiumExtraCompat.setBoolean("detailSettings", "rainSnow", false);
        }

        requestRendererReload(Minecraft.getInstance());
    }

    private static void saveTimeControlMode(TimeControlMode value) {
        if (value == null) {
            return;
        }

        NeoOptiFineClientState.config().setTimeControlMode(value);
        NeoOptiFineClientState.saveConfig();
    }

    private static void saveAutosaveInterval(AutosaveInterval value) {
        if (value == null) {
            return;
        }

        NeoOptiFineClientState.config().setAutosaveInterval(value);
        NeoOptiFineClientState.saveConfig();
        NeoAutosaveController.syncIntegratedServerInterval();
    }

    private static void saveScreenshotSize(ScreenshotSize value) {
        if (value == null) {
            return;
        }

        NeoOptiFineClientState.config().setScreenshotSize(value);
        NeoOptiFineClientState.saveConfig();
    }

    private static BackendAvailability rainSnowAvailability() {
        BackendAvailability sodiumAvailability = SodiumCompat.availability();
        BackendAvailability sodiumExtraAvailability = SodiumExtraCompat.availability("mixin.particle");
        if (sodiumAvailability == BackendAvailability.AVAILABLE && sodiumExtraAvailability == BackendAvailability.AVAILABLE) {
            return BackendAvailability.AVAILABLE;
        }

        return BackendAvailability.UNAVAILABLE;
    }

    private static BackendAvailability rainSnowVisibilityAvailability() {
        return SodiumExtraCompat.availability("mixin.particle");
    }

    private static void requestRendererReload(Minecraft minecraft) {
        if (minecraft != null && minecraft.levelRenderer != null) {
            minecraft.levelRenderer.allChanged();
        }
    }

    private static GraphicsStatus nextGraphicsStatus(GraphicsStatus current) {
        for (int index = 0; index < GRAPHICS_STATUS_VALUES.length; index++) {
            if (GRAPHICS_STATUS_VALUES[index] == current) {
                GraphicsStatus next = GRAPHICS_STATUS_VALUES[(index + 1) % GRAPHICS_STATUS_VALUES.length];
                if (IrisCompat.areShadersEnabled() && next == GraphicsStatus.FABULOUS) {
                    next = GRAPHICS_STATUS_VALUES[(index + 2) % GRAPHICS_STATUS_VALUES.length];
                }
                return next;
            }
        }

        return IrisCompat.areShadersEnabled() ? GraphicsStatus.FANCY : GRAPHICS_STATUS_VALUES[0];
    }

    private static AttackIndicatorStatus nextAttackIndicator(AttackIndicatorStatus current) {
        AttackIndicatorStatus[] values = AttackIndicatorStatus.values();
        return values[(current.ordinal() + 1) % values.length];
    }

    private static CloudStatus nextCloudStatus(CloudStatus current) {
        CloudStatus[] values = CloudStatus.values();
        return values[(current.ordinal() + 1) % values.length];
    }

    private static ParticleStatus nextParticleStatus(ParticleStatus current) {
        ParticleStatus[] values = ParticleStatus.values();
        return values[(current.ordinal() + 1) % values.length];
    }

    private static PrioritizeChunkUpdates nextChunkUpdateMode(PrioritizeChunkUpdates current) {
        PrioritizeChunkUpdates[] values = PrioritizeChunkUpdates.values();
        return values[(current.ordinal() + 1) % values.length];
    }

    private static int cycleInt(int current, int[] values) {
        for (int index = 0; index < values.length; index++) {
            if (values[index] == current) {
                return values[(index + 1) % values.length];
            }
        }

        return values[0];
    }

    private static double clampDouble(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static List<Integer> buildFramerateValues() {
        List<Integer> values = new ArrayList<>();
        values.add(AUTO_FRAMERATE_LIMIT);
        // Keep the classic Neo facade, but use Sodium's legal stepped range so the
        // first notch to the right of VSync never writes an invalid vanilla FPS value.
        for (int fps = SODIUM_FRAMERATE_STEP; fps < Options.UNLIMITED_FRAMERATE_CUTOFF; fps += SODIUM_FRAMERATE_STEP) {
            values.add(fps);
        }
        if (!values.contains(Options.UNLIMITED_FRAMERATE_CUTOFF)) {
            values.add(Options.UNLIMITED_FRAMERATE_CUTOFF);
        }
        return List.copyOf(values);
    }

    private static int readFramerateLimitValue() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return Options.UNLIMITED_FRAMERATE_CUTOFF;
        }

        Options options = minecraft.options;
        if (options.enableVsync().get()) {
            return AUTO_FRAMERATE_LIMIT;
        }

        return normalizeFramerateLimitValue(options.framerateLimit().get());
    }

    private static void saveFramerateLimitValue(int value) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return;
        }

        Options options = minecraft.options;
        int normalizedValue = normalizeFramerateLimitValue(value);
        if (normalizedValue == AUTO_FRAMERATE_LIMIT) {
            options.framerateLimit().set(Options.UNLIMITED_FRAMERATE_CUTOFF);
            options.enableVsync().set(true);
        } else if (normalizedValue >= Options.UNLIMITED_FRAMERATE_CUTOFF) {
            options.enableVsync().set(false);
            options.framerateLimit().set(Options.UNLIMITED_FRAMERATE_CUTOFF);
        } else {
            options.enableVsync().set(false);
            options.framerateLimit().set(normalizedValue);
        }
        options.save();
    }

    private static int cycleFramerateLimitValue(int current) {
        return cycleInt(normalizeFramerateLimitValue(current), toIntArray(FRAMERATE_VALUES));
    }

    private static int normalizeFramerateLimitValue(int value) {
        if (value == AUTO_FRAMERATE_LIMIT) {
            return AUTO_FRAMERATE_LIMIT;
        }

        if (value >= Options.UNLIMITED_FRAMERATE_CUTOFF) {
            return Options.UNLIMITED_FRAMERATE_CUTOFF;
        }

        int bestValue = FRAMERATE_VALUES.get(1);
        int smallestDistance = Math.abs(bestValue - value);
        for (int candidate : FRAMERATE_VALUES) {
            if (candidate == AUTO_FRAMERATE_LIMIT || candidate >= Options.UNLIMITED_FRAMERATE_CUTOFF) {
                continue;
            }

            int distance = Math.abs(candidate - value);
            if (distance < smallestDistance) {
                bestValue = candidate;
                smallestDistance = distance;
            }
        }
        return bestValue;
    }

    private static int[] toIntArray(List<Integer> values) {
        int[] array = new int[values.size()];
        for (int index = 0; index < values.size(); index++) {
            array[index] = values.get(index);
        }
        return array;
    }

    private static List<Integer> toIntegerList(int[] values) {
        List<Integer> list = new ArrayList<>(values.length);
        for (int value : values) {
            list.add(value);
        }
        return List.copyOf(list);
    }
}
