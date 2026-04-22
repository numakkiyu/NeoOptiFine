package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import net.fabricmc.loader.api.FabricLoader;

public final class OptiGuiBridge {
    private static final String MOD_ID = "optigui";

    public BackendAvailability availability() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID)
            ? BackendAvailability.AVAILABLE
            : BackendAvailability.UNAVAILABLE;
    }
}
