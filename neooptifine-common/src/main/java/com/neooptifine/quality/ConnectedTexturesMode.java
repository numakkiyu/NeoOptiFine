package com.neooptifine.quality;

public enum ConnectedTexturesMode {
    OFF,
    FAST,
    FANCY;

    private static final ConnectedTexturesMode[] VALUES = values();

    public ConnectedTexturesMode next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }
}
