package com.neooptifine.testkit.dynamiclights;

import com.neooptifine.dynamiclights.DynamicLightSource;
import com.neooptifine.dynamiclights.DynamicLightsCalculator;
import com.neooptifine.dynamiclights.DynamicLightsMode;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DynamicLightsCalculatorTest {
    @Test
    void samplesNearestDynamicSource() {
        int sampled = DynamicLightsCalculator.sampleBlockLight(
            DynamicLightsMode.FANCY,
            List.of(
                new DynamicLightSource(0.0D, 64.0D, 0.0D, 14),
                new DynamicLightSource(10.0D, 64.0D, 0.0D, 6)
            ),
            0.5D,
            64.0D,
            0.5D
        );

        assertTrue(sampled >= 13, "nearest source should dominate the sampled block light");
    }

    @Test
    void fastModeStillReturnsZeroWhenOutsideRange() {
        assertEquals(
            0,
            DynamicLightsCalculator.sampleBlockLight(
                DynamicLightsMode.FAST,
                List.of(new DynamicLightSource(0.0D, 64.0D, 0.0D, 10)),
                32.0D,
                64.0D,
                32.0D
            )
        );
    }
}
