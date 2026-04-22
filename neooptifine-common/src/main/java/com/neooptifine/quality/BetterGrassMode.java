package com.neooptifine.quality;

public enum BetterGrassMode {
    OFF,
    FAST,
    FANCY;

    private static final BetterGrassMode[] VALUES = values();

    public BetterGrassMode next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }
}
