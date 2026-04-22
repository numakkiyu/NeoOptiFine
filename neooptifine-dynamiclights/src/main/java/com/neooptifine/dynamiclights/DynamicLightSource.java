package com.neooptifine.dynamiclights;

public record DynamicLightSource(
    double x,
    double y,
    double z,
    int luminance
) {
    public DynamicLightSource {
        luminance = Math.max(0, Math.min(15, luminance));
    }
}
