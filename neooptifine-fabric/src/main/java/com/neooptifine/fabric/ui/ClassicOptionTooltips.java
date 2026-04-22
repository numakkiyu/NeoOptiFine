package com.neooptifine.fabric.ui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

final class ClassicOptionTooltips {
    private static final int MAX_TOOLTIP_LINES = 12;

    private ClassicOptionTooltips() {
    }

    static List<Component> resolve(String optionId) {
        String prefix = translationPrefix(optionId);
        if (prefix == null) {
            return List.of();
        }

        Language language = Language.getInstance();
        List<Component> lines = new ArrayList<>();
        for (int lineIndex = 1; lineIndex <= MAX_TOOLTIP_LINES; lineIndex++) {
            String key = prefix + "." + lineIndex;
            if (!language.has(key)) {
                continue;
            }

            String rawText = language.getOrDefault(key);
            if (rawText == null || rawText.isBlank()) {
                continue;
            }

            lines.add(Component.translatable(key));
        }

        return List.copyOf(lines);
    }

    private static String translationPrefix(String optionId) {
        return switch (optionId) {
            case "graphics_quality" -> "options.graphics.tooltip";
            case "render_distance" -> "options.renderDistance.tooltip";
            case "smooth_lighting" -> "options.ao.tooltip";
            case "simulation_distance" -> "options.simulationDistance.tooltip";
            case "smooth_lighting_level" -> "of.options.AO_LEVEL.tooltip";
            case "max_framerate" -> "options.framerateLimit.tooltip";
            case "gui_scale" -> "options.guiScale.tooltip";
            case "entity_shadows" -> "options.entityShadows.tooltip";
            case "brightness" -> "options.gamma.tooltip";
            case "attack_indicator" -> "options.attackIndicator.tooltip";
            case "dynamic_lights" -> "of.options.DYNAMIC_LIGHTS.tooltip";
            case "dynamic_fov" -> "of.options.DYNAMIC_FOV.tooltip";
            case "clouds" -> "options.renderClouds.tooltip";
            case "cloud_height" -> "of.options.CLOUD_HEIGHT.tooltip";
            case "trees" -> "of.options.TREES.tooltip";
            case "rain_snow" -> "options.weatherRadius.tooltip";
            case "sky" -> "of.options.SKY.tooltip";
            case "stars" -> "of.options.STARS.tooltip";
            case "sun_moon" -> "of.options.SUN_MOON.tooltip";
            case "show_capes" -> "of.options.SHOW_CAPES.tooltip";
            case "fog" -> "of.options.FOG_FANCY.tooltip";
            case "fog_start" -> "of.options.FOG_START.tooltip";
            case "view_bobbing" -> "options.viewBobbing.tooltip";
            case "held_item_tooltips" -> "of.options.HELD_ITEM_TOOLTIPS.tooltip";
            case "autosave_indicator" -> "options.autosaveIndicator.tooltip";
            case "swamp_colors" -> "of.options.SWAMP_COLORS.tooltip";
            case "vignette" -> "options.vignette.tooltip";
            case "alternate_blocks" -> "of.options.ALTERNATE_BLOCKS.tooltip";
            case "entity_distance" -> "options.entityDistanceScaling.tooltip";
            case "biome_blend_detail" -> "options.biomeBlendRadius.tooltip";
            case "mipmap_levels" -> "options.mipmapLevels.tooltip";
            case "mipmap_type" -> "of.options.MIPMAP_TYPE.tooltip";
            case "anisotropic_filtering" -> "of.options.AF_LEVEL.tooltip";
            case "antialiasing" -> "of.options.AA_LEVEL.tooltip";
            case "emissive_textures" -> "of.options.EMISSIVE_TEXTURES.tooltip";
            case "random_entities" -> "of.options.RANDOM_ENTITIES.tooltip";
            case "better_grass" -> "of.options.BETTER_GRASS.tooltip";
            case "better_snow" -> "of.options.BETTER_SNOW.tooltip";
            case "custom_fonts" -> "of.options.CUSTOM_FONTS.tooltip";
            case "custom_colors" -> "of.options.CUSTOM_COLORS.tooltip";
            case "connected_textures" -> "of.options.CONNECTED_TEXTURES.tooltip";
            case "natural_textures" -> "of.options.NATURAL_TEXTURES.tooltip";
            case "custom_sky" -> "of.options.CUSTOM_SKY.tooltip";
            case "custom_items" -> "of.options.CUSTOM_ITEMS.tooltip";
            case "custom_entity_models" -> "of.options.CUSTOM_ENTITY_MODELS.tooltip";
            case "custom_gui" -> "of.options.CUSTOM_GUIS.tooltip";
            case "quality_screen_effects" -> "options.screenEffectScale.tooltip";
            case "quality_dynamic_fov" -> "options.fovEffectScale.tooltip";
            case "chunk_updates" -> "options.prioritizeChunkUpdates.tooltip";
            case "smart_animations" -> "of.options.SMART_ANIMATIONS.tooltip";
            case "fast_render" -> "of.options.FAST_RENDER.tooltip";
            case "smooth_fps" -> "of.options.SMOOTH_FPS.tooltip";
            case "smooth_world" -> "of.options.SMOOTH_WORLD.tooltip";
            case "dynamic_updates" -> "of.options.CHUNK_UPDATES_DYNAMIC.tooltip";
            case "advanced_tooltips" -> "of.options.ADVANCED_TOOLTIPS.tooltip";
            case "lagometer" -> "of.options.LAGOMETER.tooltip";
            case "show_fps" -> "of.options.SHOW_FPS.tooltip";
            case "weather" -> "of.options.WEATHER.tooltip";
            case "time" -> "of.options.TIME.tooltip";
            case "fullscreen" -> "options.fullscreen.tooltip";
            case "fullscreen_mode" -> "options.fullscreen.resolution.tooltip";
            case "autosave" -> "of.options.AUTOSAVE_TICKS.tooltip";
            case "screenshot_size" -> "of.options.SCREENSHOT_SIZE.tooltip";
            case "gl_errors" -> "of.options.SHOW_GL_ERRORS.tooltip";
            case "telemetry" -> "of.options.TELEMETRY.tooltip";
            default -> null;
        };
    }
}
