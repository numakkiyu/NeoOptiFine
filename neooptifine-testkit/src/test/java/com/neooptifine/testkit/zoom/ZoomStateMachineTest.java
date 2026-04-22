package com.neooptifine.testkit.zoom;

import com.neooptifine.zoom.ZoomStateMachine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZoomStateMachineTest {
    @Test
    void zoomMovesTowardClassicQuarterFactor() {
        ZoomStateMachine machine = new ZoomStateMachine();
        machine.setZoomHeld(true);

        float nextFactor = machine.tickTowardsTarget(0.5f);

        assertTrue(nextFactor < 1.0f);
        assertEquals(0.5f, nextFactor, 0.0001f);
    }

    @Test
    void advanceInterpolatesTowardZoomAndBackToNormal() {
        ZoomStateMachine machine = new ZoomStateMachine();
        machine.setZoomHeld(true);

        machine.advance(1_000_000_000L);
        machine.advance(1_060_000_000L);

        assertTrue(machine.currentZoomFactor() < 1.0f);
        assertTrue(machine.currentZoomFactor() > 0.25f);
        assertTrue(machine.currentSensitivityMultiplier() < 1.0D);

        machine.release();
        machine.advance(1_120_000_000L);
        machine.advance(1_240_000_000L);

        assertEquals(1.0f, machine.currentZoomFactor(), 0.0001f);
        assertEquals(1.0D, machine.currentSensitivityMultiplier(), 0.0001D);
    }

    @Test
    void resetClearsResidualZoomState() {
        ZoomStateMachine machine = new ZoomStateMachine();
        machine.setZoomHeld(true);
        machine.advance(1_000_000_000L);
        machine.advance(1_120_000_000L);
        assertTrue(machine.shouldApplyZoom());

        machine.reset();

        assertEquals(1.0f, machine.currentZoomFactor(), 0.0001f);
        assertFalse(machine.zoomHeld());
        assertFalse(machine.shouldApplyZoom());
    }
}
