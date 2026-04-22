package com.neooptifine.fabric;

import com.neooptifine.config.AutosaveInterval;
import com.neooptifine.fabric.mixin.client.MinecraftServerAutosaveAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;

public final class NeoAutosaveController {
    private NeoAutosaveController() {
    }

    public static int currentIntervalTicks() {
        AutosaveInterval interval = NeoOptiFineClientState.config().autosaveInterval();
        return interval == null ? AutosaveInterval.SIX_MINUTES.ticks() : interval.ticks();
    }

    public static void syncIntegratedServerInterval() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }

        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server == null) {
            return;
        }

        int intervalTicks = currentIntervalTicks();
        server.execute(() -> ((MinecraftServerAutosaveAccessor) server).neooptifine$setTicksUntilAutosave(intervalTicks));
    }
}
