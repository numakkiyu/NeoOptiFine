package com.neooptifine.zoom;

public final class ZoomStateMachine implements ZoomService {
    private final float normalFactor;
    private float currentFactor;
    private boolean zoomEnabled;
    private boolean zoomHeld;
    private float configuredZoomFactor;
    private float sensitivityMultiplier;
    private long smoothingNanos;
    private long lastUpdateNanos;

    public ZoomStateMachine() {
        this(1.0f, 0.25f, 120L, 0.35f);
    }

    public ZoomStateMachine(float normalFactor, float zoomFactor, long smoothingMs, float sensitivityMultiplier) {
        this.normalFactor = normalFactor;
        this.configuredZoomFactor = clamp(zoomFactor, 0.05f, 1.0f);
        this.sensitivityMultiplier = clamp(sensitivityMultiplier, 0.05f, 1.0f);
        this.smoothingNanos = Math.max(1L, smoothingMs) * 1_000_000L;
        this.currentFactor = normalFactor;
        this.zoomEnabled = true;
    }

    @Override
    public boolean zoomHeld() {
        return zoomHeld;
    }

    @Override
    public boolean shouldApplyZoom() {
        return zoomEnabled && (zoomHeld || Math.abs(currentFactor - normalFactor) > 0.0005f);
    }

    @Override
    public float currentZoomFactor() {
        return currentFactor;
    }

    @Override
    public double currentSensitivityMultiplier() {
        float target = zoomTargetFactor();
        if (target >= normalFactor - 0.0005f) {
            return 1.0D;
        }

        float progress = (normalFactor - currentFactor) / (normalFactor - target);
        float clampedProgress = clamp(progress, 0.0f, 1.0f);
        return lerp(1.0f, sensitivityMultiplier, clampedProgress);
    }

    @Override
    public void setZoomEnabled(boolean zoomEnabled) {
        this.zoomEnabled = zoomEnabled;
        if (!zoomEnabled) {
            this.zoomHeld = false;
        }
    }

    @Override
    public void setZoomHeld(boolean zoomHeld) {
        this.zoomHeld = zoomEnabled && zoomHeld;
    }

    public void configure(float zoomFactor, long smoothingMs, float sensitivityMultiplier) {
        this.configuredZoomFactor = clamp(zoomFactor, 0.05f, 1.0f);
        this.smoothingNanos = Math.max(1L, smoothingMs) * 1_000_000L;
        this.sensitivityMultiplier = clamp(sensitivityMultiplier, 0.05f, 1.0f);
        if (currentFactor < configuredZoomFactor) {
            currentFactor = configuredZoomFactor;
        }
    }

    @Override
    public void advance(long nowNanos) {
        if (lastUpdateNanos == 0L) {
            lastUpdateNanos = nowNanos;
            return;
        }

        long elapsed = Math.max(0L, nowNanos - lastUpdateNanos);
        lastUpdateNanos = nowNanos;
        if (elapsed == 0L) {
            return;
        }

        float target = zoomTargetFactor();
        if (smoothingNanos <= 0L) {
            currentFactor = target;
            return;
        }

        float delta = clamp((float) elapsed / (float) smoothingNanos, 0.0f, 1.0f);
        currentFactor = lerp(currentFactor, target, delta);
        if (Math.abs(currentFactor - target) <= 0.0005f) {
            currentFactor = target;
        }
    }

    @Override
    public void release() {
        zoomHeld = false;
    }

    @Override
    public void reset() {
        zoomHeld = false;
        currentFactor = normalFactor;
        lastUpdateNanos = 0L;
    }

    public float tickTowardsTarget(float step) {
        float target = zoomTargetFactor();
        if (Math.abs(target - currentFactor) <= step) {
            currentFactor = target;
            return currentFactor;
        }

        currentFactor += Math.copySign(step, target - currentFactor);
        return currentFactor;
    }

    private float zoomTargetFactor() {
        return zoomEnabled && zoomHeld ? configuredZoomFactor : normalFactor;
    }

    private static float lerp(float start, float end, float delta) {
        return start + ((end - start) * delta);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
