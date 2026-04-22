package com.neooptifine.fabric.ui;

import com.neooptifine.config.AutosaveInterval;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.config.MipmapSamplingMode;
import com.neooptifine.config.ScreenshotSize;
import com.neooptifine.config.TimeControlMode;
import com.neooptifine.dynamiclights.DynamicLightsMode;
import com.neooptifine.fabric.compat.SodiumCompat.GraphicsQualityValue;
import com.neooptifine.quality.AntialiasingMode;
import com.neooptifine.quality.BetterGrassMode;
import com.neooptifine.quality.ConnectedTexturesMode;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

final class ClassicOptionValueFormatter {
    private ClassicOptionValueFormatter() {
    }

    static Component formatOptionValue(String labelKey, Component value) {
        return Component.translatable(
            NeoOptiFineLanguageKeys.FORMAT_OPTION_VALUE,
            Component.translatable(labelKey),
            value
        );
    }

    static Component onOff(boolean enabled) {
        return Component.translatable(enabled ? "options.on" : "options.off");
    }

    static Component offMaximum(boolean enabled) {
        return enabled
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_MAXIMUM)
            : Component.translatable("options.off");
    }

    static Component graphics(GraphicsStatus status) {
        if (status == null) {
            return unavailable();
        }

        return switch (status) {
            case FAST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case FANCY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
            case FABULOUS -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FABULOUS);
        };
    }

    static Component attackIndicator(AttackIndicatorStatus status) {
        return Component.translatable(status.getKey());
    }

    static Component clouds(CloudStatus status) {
        return Component.translatable(status.getKey());
    }

    static Component dynamicLights(DynamicLightsMode mode) {
        if (mode == null) {
            return unavailable();
        }

        return switch (mode) {
            case OFF -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
            case FAST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case FANCY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
        };
    }

    static Component particles(ParticleStatus status) {
        return Component.translatable(status.getKey());
    }

    static Component chunkUpdates(PrioritizeChunkUpdates status) {
        return Component.translatable(status.getKey());
    }

    static Component renderDistance(int chunks) {
        return Component.translatable("options.chunks", chunks);
    }

    static Component guiScale(int value) {
        return value == Options.AUTO_GUI_SCALE
            ? Component.translatable("options.guiScale.auto")
            : Component.literal(Integer.toString(value));
    }

    static Component framerateLimit(int value) {
        return value == ClassicOptionCatalog.AUTO_FRAMERATE_LIMIT
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_VERTICAL_SYNC)
            : value >= Options.UNLIMITED_FRAMERATE_CUTOFF
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_UNLIMITED)
            : Component.literal(value + " FPS");
    }

    static Component brightness(double value) {
        if (value <= 0.01D) {
            return Component.translatable(NeoOptiFineLanguageKeys.VALUE_DIM);
        }

        if (Math.abs(value - 0.5D) <= 0.01D) {
            return Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
        }

        return value >= 0.99D
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_BRIGHT)
            : percent(value);
    }

    static Component percent(double value) {
        return Component.literal((int) Math.round(value * 100.0D) + "%");
    }

    static Component number(int value) {
        return Component.literal(Integer.toString(value));
    }

    static Component fogDistance(int value) {
        return switch (value) {
            case 0 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
            case 4 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case 8 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_SMOOTH);
            default -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
        };
    }

    static Component fogStart(int value) {
        return Component.literal(String.format(java.util.Locale.ROOT, "%.1f", value / 100.0D));
    }

    static Component cloudHeight(int value) {
        return value <= 0
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF)
            : Component.literal(Integer.toString(value));
    }

    static Component biomeBlend(int value) {
        if (value <= 0) {
            return Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
        }

        int size = (value * 2) + 1;
        MutableComponent label = Component.literal(size + "x" + size);
        Component descriptor = switch (value) {
            case 1 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case 2 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_NORMAL);
            case 3 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_SMOOTH);
            default -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_ULTRA);
        };
        return label.append(Component.literal("(")).append(descriptor).append(Component.literal(")"));
    }

    static Component defaultValue() {
        return Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
    }

    static Component timeControlMode(TimeControlMode value) {
        if (value == null) {
            return unavailable();
        }

        return switch (value) {
            case DEFAULT -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
            case DAY_ONLY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_DAY_ONLY);
            case NIGHT_ONLY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_NIGHT_ONLY);
        };
    }

    static Component autosaveInterval(AutosaveInterval value) {
        if (value == null) {
            return unavailable();
        }

        return switch (value) {
            case THIRTY_SECONDS -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_AUTOSAVE_30S);
            case THREE_MINUTES -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_AUTOSAVE_3M);
            case SIX_MINUTES -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_AUTOSAVE_6M);
            case TWELVE_MINUTES -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_AUTOSAVE_12M);
            case TWENTY_FOUR_MINUTES -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_AUTOSAVE_24M);
        };
    }

    static Component screenshotSize(ScreenshotSize value) {
        if (value == null) {
            return unavailable();
        }

        return switch (value) {
            case DEFAULT -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
            case X2 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_SCREENSHOT_X2);
            case X3 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_SCREENSHOT_X3);
            case X4 -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_SCREENSHOT_X4);
        };
    }

    static Component sodiumGraphicsQuality(GraphicsQualityValue value) {
        if (value == null) {
            return unavailable();
        }

        return switch (value) {
            case DEFAULT -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
            case FAST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case FANCY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
        };
    }

    static Component weatherMode(ClassicWeatherMode value) {
        if (value == null) {
            return unavailable();
        }

        return switch (value) {
            case DEFAULT -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
            case FAST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case FANCY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
            case OFF -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
        };
    }

    static Component mipmapSamplingMode(MipmapSamplingMode mode) {
        if (mode == null) {
            return unavailable();
        }

        return switch (mode) {
            case DEFAULT -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT);
            case NEAREST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_NEAREST);
            case LINEAR -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_LINEAR);
        };
    }

    static Component anisotropicFiltering(int level) {
        return level <= 1
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF)
            : Component.literal(level + "x");
    }

    static Component antialiasingMode(AntialiasingMode mode) {
        if (mode == null) {
            return unavailable();
        }

        return mode.enabled()
            ? Component.literal(mode.samples() + "x")
            : Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
    }

    static Component betterGrassMode(BetterGrassMode mode) {
        if (mode == null) {
            return unavailable();
        }

        return switch (mode) {
            case OFF -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
            case FAST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case FANCY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
        };
    }

    static Component connectedTexturesMode(ConnectedTexturesMode mode) {
        if (mode == null) {
            return unavailable();
        }

        return switch (mode) {
            case OFF -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
            case FAST -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FAST);
            case FANCY -> Component.translatable(NeoOptiFineLanguageKeys.VALUE_FANCY);
        };
    }

    static Component defaultOrOff(boolean enabled) {
        return enabled
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_DEFAULT)
            : Component.translatable(NeoOptiFineLanguageKeys.VALUE_OFF);
    }

    static Component fullscreenMode(String value) {
        return value == null || value.isBlank()
            ? Component.translatable(NeoOptiFineLanguageKeys.VALUE_CURRENT)
            : Component.literal(value);
    }

    static Component unavailable() {
        return Component.translatable(NeoOptiFineLanguageKeys.VALUE_UNAVAILABLE);
    }

    static Component translationKey(String key) {
        return Component.translatable(key);
    }
}
