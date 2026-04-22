package com.neooptifine.zoom;

public interface ZoomService {
    boolean zoomHeld();

    boolean shouldApplyZoom();

    float currentZoomFactor();

    double currentSensitivityMultiplier();

    void setZoomEnabled(boolean zoomEnabled);

    void setZoomHeld(boolean zoomHeld);

    void advance(long nowNanos);

    void release();

    void reset();
}
