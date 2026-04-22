package com.neooptifine.config;

public enum MipmapSamplingMode {
    DEFAULT,
    NEAREST,
    LINEAR;

    public MipmapSamplingMode next() {
        return switch (this) {
            case DEFAULT -> NEAREST;
            case NEAREST -> LINEAR;
            case LINEAR -> DEFAULT;
        };
    }
}
