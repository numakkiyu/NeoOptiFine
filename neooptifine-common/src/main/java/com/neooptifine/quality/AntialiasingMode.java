package com.neooptifine.quality;

public enum AntialiasingMode {
    OFF(0),
    MSAA_2X(2),
    MSAA_4X(4),
    MSAA_6X(6),
    MSAA_8X(8),
    MSAA_12X(12),
    MSAA_16X(16);

    private static final AntialiasingMode[] VALUES = values();

    private final int samples;

    AntialiasingMode(int samples) {
        this.samples = samples;
    }

    public int samples() {
        return samples;
    }

    public boolean enabled() {
        return this != OFF;
    }

    public AntialiasingMode next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }
}
