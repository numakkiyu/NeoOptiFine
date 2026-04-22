package com.neooptifine.fabric.dynamiclights;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.core.BlockPos;

public final class SodiumDynamicLightBridge {
    public static final ThreadLocal<BlockPos.MutableBlockPos> CURRENT_POS =
        ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private SodiumDynamicLightBridge() {
    }

    public static int apply(BlockPos pos, int word, int lightmap) {
        if (((word >>> 30) & 1) != 0) {
            return lightmap;
        }

        return NeoOptiFineClientState.dynamicLights().getLightmapWithDynamicLight(
            NeoOptiFineClientState.dynamicLights().getDynamicLightLevel(pos),
            lightmap
        );
    }
}
