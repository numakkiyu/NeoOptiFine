package com.neooptifine.fabric.ui;

import com.neooptifine.fabric.compat.SodiumCompat.GraphicsQualityValue;

enum ClassicWeatherMode {
    DEFAULT,
    FAST,
    FANCY,
    OFF;

    ClassicWeatherMode next() {
        return switch (this) {
            case DEFAULT -> FAST;
            case FAST -> FANCY;
            case FANCY -> OFF;
            case OFF -> DEFAULT;
        };
    }

    boolean isEnabled() {
        return this != OFF;
    }

    GraphicsQualityValue toGraphicsQualityValue() {
        return switch (this) {
            case DEFAULT -> GraphicsQualityValue.DEFAULT;
            case FAST -> GraphicsQualityValue.FAST;
            case FANCY -> GraphicsQualityValue.FANCY;
            case OFF -> GraphicsQualityValue.DEFAULT;
        };
    }

    static ClassicWeatherMode fromGraphicsQualityValue(GraphicsQualityValue value) {
        if (value == null) {
            return DEFAULT;
        }

        return switch (value) {
            case DEFAULT -> DEFAULT;
            case FAST -> FAST;
            case FANCY -> FANCY;
        };
    }
}
