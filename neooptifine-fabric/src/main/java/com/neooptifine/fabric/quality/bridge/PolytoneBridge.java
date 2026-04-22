package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import net.fabricmc.loader.api.FabricLoader;

public final class PolytoneBridge {
    private static final String MOD_ID = "polytone";

    public BackendAvailability availability() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID)
            ? BackendAvailability.AVAILABLE
            : BackendAvailability.UNAVAILABLE;
    }
}
