package com.neooptifine.fabric.quality;

import com.neooptifine.quality.QualityReloadScope;
import net.minecraft.client.Minecraft;

public final class NeoQualityReloadCoordinator {
    private volatile QualityReloadScope pendingScope = QualityReloadScope.NONE;

    public void request(QualityReloadScope scope) {
        if (scope == null) {
            return;
        }

        pendingScope = pendingScope.merge(scope);
    }

    public void flush(Minecraft minecraft) {
        QualityReloadScope scope = pendingScope;
        if (scope == QualityReloadScope.NONE || minecraft == null) {
            return;
        }

        pendingScope = QualityReloadScope.NONE;
        if (scope == QualityReloadScope.FULL) {
            minecraft.reloadResourcePacks();
        }
        if (scope.requiresRendererReload() && minecraft.levelRenderer != null) {
            minecraft.levelRenderer.allChanged();
        }
    }
}
