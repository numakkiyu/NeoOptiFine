package com.neooptifine.fabric.zoom;

import com.neooptifine.config.NeoOptiFineConfig;
import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.zoom.ZoomStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class NeoZoomController {
    private final ZoomStateMachine state = new ZoomStateMachine();
    private KeyMapping keyMapping;

    public void bind(KeyMapping keyMapping) {
        this.keyMapping = keyMapping;
    }

    public void sync(Minecraft minecraft) {
        NeoOptiFineConfig config = NeoOptiFineClientState.config();
        state.configure((float) config.zoomFactor(), config.zoomSmoothingMs(), (float) config.zoomSensitivityMultiplier());
        state.setZoomEnabled(config.zoomEnabled());

        if (!config.zoomEnabled()) {
            state.reset();
            return;
        }

        if (minecraft.player == null || minecraft.level == null || minecraft.player.isDeadOrDying() || !minecraft.isWindowActive()) {
            state.reset();
            return;
        }

        if (minecraft.player.isScoping()) {
            state.release();
            return;
        }

        boolean ingame = minecraft.screen == null && minecraft.mouseHandler.isMouseGrabbed();
        if (!ingame) {
            state.release();
            return;
        }

        state.setZoomHeld(keyMapping != null && keyMapping.isDown());
    }

    public double applyFov(double baseFov, Minecraft minecraft) {
        if (!isApplicable(minecraft)) {
            return baseFov;
        }

        state.advance(System.nanoTime());
        return baseFov * state.currentZoomFactor();
    }

    public double applyMouseDelta(double delta, Minecraft minecraft) {
        if (!isApplicable(minecraft)) {
            return delta;
        }

        state.advance(System.nanoTime());
        return delta * state.currentSensitivityMultiplier();
    }

    private boolean isApplicable(Minecraft minecraft) {
        return minecraft.player != null && minecraft.level != null && !minecraft.player.isScoping() && state.shouldApplyZoom();
    }
}
