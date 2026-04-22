package com.neooptifine.quality;

import com.neooptifine.mapping.BackendAvailability;

public record QualityFeatureState(
    QualityFeatureId featureId,
    QualityOwner owner,
    BackendAvailability availability,
    QualityReloadScope reloadScope,
    boolean enabled,
    boolean partiallyImplemented,
    String note
) {
}
