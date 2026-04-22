package com.neooptifine.mapping;

import java.time.Instant;
import java.util.Objects;

public record ConfigDiagnostic(
    String optionId,
    String backendName,
    BackendAvailability availability,
    Object previousValue,
    Object attemptedValue,
    Object currentValue,
    boolean applied,
    boolean rolledBack,
    String message,
    Instant timestamp,
    Throwable error
) {
    public ConfigDiagnostic {
        Objects.requireNonNull(optionId, "optionId");
        Objects.requireNonNull(backendName, "backendName");
        Objects.requireNonNull(availability, "availability");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(timestamp, "timestamp");
    }
}
