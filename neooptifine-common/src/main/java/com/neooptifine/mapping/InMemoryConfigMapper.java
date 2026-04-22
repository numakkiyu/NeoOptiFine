package com.neooptifine.mapping;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryConfigMapper implements ConfigMapper {
    private final Map<String, ClassicOptionController<?>> controllers = new LinkedHashMap<>();
    private final Map<String, OptionMapping> mappings = new LinkedHashMap<>();
    private final Map<String, ConfigDiagnostic> diagnostics = new LinkedHashMap<>();

    @Override
    public void register(ClassicOptionController<?> controller) {
        controllers.put(controller.optionId(), controller);
    }

    @Override
    public void register(ClassicOptionController<?> controller, OptionMapping mapping) {
        register(controller);
        mappings.put(mapping.classicKey(), mapping);
    }

    @Override
    public Optional<ClassicOptionController<?>> find(String optionId) {
        return Optional.ofNullable(controllers.get(optionId));
    }

    @Override
    public Collection<ClassicOptionController<?>> options() {
        return Collections.unmodifiableCollection(controllers.values());
    }

    @Override
    public Optional<OptionMapping> mapping(String optionId) {
        return Optional.ofNullable(mappings.get(optionId));
    }

    @Override
    public Collection<OptionMapping> mappings() {
        return Collections.unmodifiableCollection(mappings.values());
    }

    @Override
    public <T> ConfigWriteResult<T> write(String optionId, T value) {
        ClassicOptionController<T> controller = findTyped(optionId);
        if (controller == null) {
            ConfigWriteResult<T> result = new ConfigWriteResult<>(
                optionId,
                "neooptifine",
                BackendAvailability.UNAVAILABLE,
                null,
                value,
                null,
                false,
                false,
                "No controller registered for option '" + optionId + "'.",
                new IllegalArgumentException("No controller registered for option '" + optionId + "'.")
            );
            diagnostics.put(optionId, result.toDiagnostic());
            return result;
        }

        ConfigWriteResult<T> result = writeUnchecked(controller, value);
        diagnostics.put(optionId, result.toDiagnostic());
        return result;
    }

    @Override
    public ConfigWriteResult<?> cycle(String optionId) {
        ClassicOptionController<?> controller = controllers.get(optionId);
        if (controller == null) {
            return write(optionId, null);
        }

        return cycleUnchecked(controller);
    }

    @Override
    public ConfigTransaction beginTransaction(String description) {
        return new MapperTransaction(description == null ? "" : description);
    }

    @Override
    public Optional<ConfigDiagnostic> diagnostic(String optionId) {
        return Optional.ofNullable(diagnostics.get(optionId));
    }

    @Override
    public Collection<ConfigDiagnostic> diagnostics() {
        return Collections.unmodifiableCollection(diagnostics.values());
    }

    @SuppressWarnings("unchecked")
    private <T> ClassicOptionController<T> findTyped(String optionId) {
        return (ClassicOptionController<T>) controllers.get(optionId);
    }

    private <T> ConfigWriteResult<T> cycleUnchecked(ClassicOptionController<T> controller) {
        return write(controller.optionId(), controller.nextValue());
    }

    private <T> ConfigWriteResult<T> writeUnchecked(ClassicOptionController<T> controller, T value) {
        T previousValue = controller.read();
        BackendAvailability availability = controller.availability();
        if (availability == BackendAvailability.UNAVAILABLE) {
            return new ConfigWriteResult<>(
                controller.optionId(),
                controller.backendName(),
                availability,
                previousValue,
                value,
                previousValue,
                false,
                false,
                "Option is unavailable for the current backend state.",
                null
            );
        }

        try {
            controller.write(value);
            return new ConfigWriteResult<>(
                controller.optionId(),
                controller.backendName(),
                availability,
                previousValue,
                value,
                controller.read(),
                true,
                false,
                "Applied.",
                null
            );
        } catch (Throwable error) {
            boolean rolledBack = false;
            Throwable rollbackError = error;
            T currentValue = previousValue;
            try {
                controller.write(previousValue);
                currentValue = controller.read();
                rolledBack = true;
            } catch (Throwable rollbackFailure) {
                error.addSuppressed(rollbackFailure);
                rollbackError = error;
                try {
                    currentValue = controller.read();
                } catch (Throwable ignored) {
                    currentValue = previousValue;
                }
            }

            return new ConfigWriteResult<>(
                controller.optionId(),
                controller.backendName(),
                availability,
                previousValue,
                value,
                currentValue,
                false,
                rolledBack,
                rolledBack ? "Write failed and was rolled back." : "Write failed and rollback also failed.",
                rollbackError
            );
        }
    }

    @SuppressWarnings("unchecked")
    private <T> ConfigWriteResult<T> rollbackAppliedWrite(ConfigWriteResult<T> result) {
        ClassicOptionController<T> controller = (ClassicOptionController<T>) controllers.get(result.optionId());
        if (controller == null) {
            return result.withRollback(result.currentValue(), "Rollback skipped because the controller is missing.", result.error());
        }

        try {
            controller.write(result.previousValue());
            return result.withRollback(controller.read(), "Rolled back after transaction failure.", result.error());
        } catch (Throwable rollbackFailure) {
            Throwable base = result.error();
            if (base != null) {
                base.addSuppressed(rollbackFailure);
            }
            return result.withRollback(result.currentValue(), "Rollback failed after transaction failure.", base == null ? rollbackFailure : base);
        }
    }

    private final class MapperTransaction implements ConfigTransaction {
        private final String description;
        private final List<StagedWrite<?>> stagedWrites = new ArrayList<>();
        private boolean committed;
        private boolean commitAttempted;

        private MapperTransaction(String description) {
            this.description = description;
        }

        @Override
        public <T> ConfigTransaction stage(String optionId, T value) {
            stagedWrites.add(new StagedWrite<>(optionId, value));
            return this;
        }

        @Override
        public ConfigTransactionResult commit() {
            commitAttempted = true;
            List<ConfigWriteResult<?>> results = new ArrayList<>();
            for (StagedWrite<?> stagedWrite : stagedWrites) {
                ConfigWriteResult<?> result = write(stagedWrite.optionId(), stagedWrite.value());
                results.add(result);
                if (!result.applied()) {
                    for (int index = results.size() - 2; index >= 0; index--) {
                        ConfigWriteResult<?> prior = results.get(index);
                        if (prior.applied()) {
                            ConfigWriteResult<?> rolledBack = rollbackAppliedWrite(prior);
                            results.set(index, rolledBack);
                            diagnostics.put(rolledBack.optionId(), rolledBack.toDiagnostic());
                        }
                    }
                    committed = false;
                    return new ConfigTransactionResult(results, false);
                }
            }

            committed = true;
            return new ConfigTransactionResult(results, true);
        }

        @Override
        public boolean committed() {
            return committed;
        }

        @Override
        public void close() {
            if (!committed && !commitAttempted && !stagedWrites.isEmpty()) {
                diagnostics.put(
                    "transaction:" + description.hashCode(),
                    new ConfigDiagnostic(
                        "transaction",
                        "neooptifine",
                        BackendAvailability.OPTIONAL,
                        null,
                        null,
                        null,
                        false,
                        false,
                        "Transaction '" + description + "' was closed without commit.",
                        java.time.Instant.now(),
                        null
                    )
                );
            }
        }
    }

    private record StagedWrite<T>(String optionId, T value) {
    }
}
