package com.neooptifine.testkit.render;

import com.neooptifine.util.AmbientOcclusionStrength;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AmbientOcclusionStrengthTest {
    @Test
    void zeroStrengthRestoresClassicNoAoBrightness() {
        float[] brightness = {0.2F, 0.4F, 0.6F, 0.8F};

        AmbientOcclusionStrength.apply(brightness, 0.0D);

        assertArrayEquals(new float[] {1.0F, 1.0F, 1.0F, 1.0F}, brightness, 0.0001F);
    }

    @Test
    void halfStrengthInterpolatesTowardUnshadedBrightness() {
        assertEquals(0.6F, AmbientOcclusionStrength.apply(0.2F, 0.5D), 0.0001F);
        assertEquals(0.85F, AmbientOcclusionStrength.apply(0.7F, 0.5D), 0.0001F);
    }

    @Test
    void fullStrengthLeavesBackendAoUntouched() {
        float[] brightness = {0.35F, 0.55F, 0.75F, 0.95F};

        AmbientOcclusionStrength.apply(brightness, 1.0D);

        assertArrayEquals(new float[] {0.35F, 0.55F, 0.75F, 0.95F}, brightness, 0.0001F);
    }

    @Test
    void sanitizeClampsOutOfRangeValues() {
        assertEquals(0.0F, AmbientOcclusionStrength.sanitize(-2.0D), 0.0001F);
        assertEquals(1.0F, AmbientOcclusionStrength.sanitize(3.0D), 0.0001F);
    }
}
