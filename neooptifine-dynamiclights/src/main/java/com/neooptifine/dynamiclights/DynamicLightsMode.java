package com.neooptifine.dynamiclights;

public enum DynamicLightsMode {
    OFF,
    FAST,
    FANCY;

    public DynamicLightsMode next() {
        return switch (this) {
            case OFF -> FAST;
            case FAST -> FANCY;
            case FANCY -> OFF;
        };
    }
}
