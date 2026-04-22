package com.neooptifine.mapping;

import java.time.Instant;
import java.util.Objects;

public record ConfigWriteResult<T>(
    String optionId,
    String backendName,
    BackendAvailability availability,
    T previousValue,
    T attemptedValue,
    T currentValue,
    boolean applied,
    boolean rolledBack,
    String message,
    Throwable error
) {
    public ConfigWriteResult {
        Objects.requireNonNull(optionId, "optionId");
        Objects.requireNonNull(backendName, "backendName");
        Objects.requireNonNull(availability, "availability");
        Objects.requireNonNull(message, "message");
    }

    public ConfigDiagnostic toDiagnostic() {
        return new ConfigDiagnostic(
            optionId,
            backendName,
            availability,
            previousValue,
            attemptedValue,
            currentValue,
            applied,
            rolledBack,
            message,
            Instant.now(),
            error
        );
    }

    public ConfigWriteResult<T> withRollback(T rolledBackValue, String rollbackMessage, Throwable rollbackError) {
        return new ConfigWriteResult<>(
            optionId,
            backendName,
            availability,
            previousValue,
            attemptedValue,
            rolledBackValue,
            applied,
            true,
            rollbackMessage,
            rollbackError
        );
    }
}
