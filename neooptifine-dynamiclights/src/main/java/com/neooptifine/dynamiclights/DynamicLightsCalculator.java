package com.neooptifine.dynamiclights;

import java.util.List;

public final class DynamicLightsCalculator {
    private DynamicLightsCalculator() {
    }

    public static int sampleBlockLight(
        DynamicLightsMode mode,
        List<DynamicLightSource> sources,
        double sampleX,
        double sampleY,
        double sampleZ
    ) {
        if (mode == DynamicLightsMode.OFF || sources.isEmpty()) {
            return 0;
        }

        double best = 0.0D;
        for (DynamicLightSource source : sources) {
            if (source.luminance() <= 0) {
                continue;
            }

            double dx = sampleX - source.x();
            double dy = sampleY - source.y();
            double dz = sampleZ - source.z();
            double distance = Math.sqrt((dx * dx) + (dy * dy) + (dz * dz));
            if (distance >= source.luminance()) {
                continue;
            }

            double value = Math.max(0.0D, source.luminance() - distance);
            if (mode == DynamicLightsMode.FAST) {
                value = Math.floor(value);
            }
            best = Math.max(best, value);
            if (best >= 15.0D) {
                break;
            }
        }

        return Math.max(0, Math.min(15, (int) Math.round(best)));
    }
}
