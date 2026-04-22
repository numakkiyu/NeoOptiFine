package com.neooptifine.util;

public final class AmbientOcclusionStrength {
    private static final float MIN_LEVEL = 0.0F;
    private static final float MAX_LEVEL = 1.0F;

    private AmbientOcclusionStrength() {
    }

    public static float sanitize(double level) {
        if (!Double.isFinite(level)) {
            return MAX_LEVEL;
        }

        return (float) Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
    }

    public static float apply(float shadedBrightness, double level) {
        float strength = sanitize(level);
        return apply(shadedBrightness, strength);
    }

    public static void apply(float[] brightness, double level) {
        if (brightness == null || brightness.length == 0) {
            return;
        }

        float strength = sanitize(level);
        if (strength >= MAX_LEVEL) {
            return;
        }

        for (int index = 0; index < brightness.length; index++) {
            brightness[index] = apply(brightness[index], strength);
        }
    }

    private static float apply(float shadedBrightness, float strength) {
        return 1.0F + ((shadedBrightness - 1.0F) * strength);
    }
}
