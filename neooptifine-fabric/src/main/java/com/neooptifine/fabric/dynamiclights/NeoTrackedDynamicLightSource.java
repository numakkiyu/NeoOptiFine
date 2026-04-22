package com.neooptifine.fabric.dynamiclights;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.Level;

/**
 * Portions of this tracking contract are adapted from SodiumDynamicLights (MIT).
 */
public interface NeoTrackedDynamicLightSource {
    double neooptifine$getDynamicLightX();
    double neooptifine$getDynamicLightY();
    double neooptifine$getDynamicLightZ();
    Level neooptifine$getDynamicLightLevel();
    int neooptifine$getLuminance();
    void neooptifine$dynamicLightTick();
    void neooptifine$resetDynamicLight();
    boolean neooptifine$isDynamicLightEnabled();
    void neooptifine$setDynamicLightEnabled(boolean enabled);
    boolean neooptifine$shouldUpdateDynamicLight();
    boolean neooptifine$updateDynamicLight(LevelRenderer renderer);
    void neooptifine$scheduleTrackedSectionsRebuild(LevelRenderer renderer);
    void neooptifine$clearTrackedSections();
}
