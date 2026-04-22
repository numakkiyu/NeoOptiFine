package com.neooptifine.config;

public enum ScreenshotSize {
    DEFAULT(1),
    X2(2),
    X3(3),
    X4(4);

    private final int scale;

    ScreenshotSize(int scale) {
        this.scale = scale;
    }

    public int scale() {
        return scale;
    }

    public ScreenshotSize next() {
        ScreenshotSize[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
