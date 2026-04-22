package com.neooptifine.quality;

public enum QualityReloadScope {
    NONE(0, false),
    ENTITY(1, true),
    SKY(2, true),
    WORLD_RENDERER(3, true),
    FULL(4, true);

    private final int priority;
    private final boolean rendererReload;

    QualityReloadScope(int priority, boolean rendererReload) {
        this.priority = priority;
        this.rendererReload = rendererReload;
    }

    public boolean requiresRendererReload() {
        return rendererReload;
    }

    public QualityReloadScope merge(QualityReloadScope other) {
        if (other == null || other.priority <= priority) {
            return this;
        }

        return other;
    }
}
