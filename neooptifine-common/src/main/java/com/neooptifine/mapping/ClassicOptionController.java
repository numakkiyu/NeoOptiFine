package com.neooptifine.mapping;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class ClassicOptionController<T> {
    private final String optionId;
    private final String labelKey;
    private final String backendName;
    private final Supplier<T> reader;
    private final Consumer<T> writer;
    private final UnaryOperator<T> cycleFunction;
    private final Supplier<BackendAvailability> availabilitySupplier;

    public ClassicOptionController(
        String optionId,
        String labelKey,
        Supplier<T> reader,
        Consumer<T> writer,
        UnaryOperator<T> cycleFunction,
        Supplier<BackendAvailability> availabilitySupplier
    ) {
        this(optionId, labelKey, "neooptifine", reader, writer, cycleFunction, availabilitySupplier);
    }

    public ClassicOptionController(
        String optionId,
        String labelKey,
        String backendName,
        Supplier<T> reader,
        Consumer<T> writer,
        UnaryOperator<T> cycleFunction,
        Supplier<BackendAvailability> availabilitySupplier
    ) {
        this.optionId = requireNonBlank(optionId, "optionId");
        this.labelKey = requireNonBlank(labelKey, "labelKey");
        this.backendName = requireNonBlank(backendName, "backendName");
        this.reader = Objects.requireNonNull(reader, "reader");
        this.writer = Objects.requireNonNull(writer, "writer");
        this.cycleFunction = Objects.requireNonNull(cycleFunction, "cycleFunction");
        this.availabilitySupplier = Objects.requireNonNull(availabilitySupplier, "availabilitySupplier");
    }

    public String optionId() {
        return optionId;
    }

    public String labelKey() {
        return labelKey;
    }

    public String backendName() {
        return backendName;
    }

    public T read() {
        return reader.get();
    }

    public void write(T value) {
        writer.accept(value);
    }

    public T nextValue() {
        return cycleFunction.apply(read());
    }

    public T cycle() {
        if (!isInteractive()) {
            return read();
        }

        T nextValue = nextValue();
        write(nextValue);
        return nextValue;
    }

    public BackendAvailability availability() {
        return availabilitySupplier.get();
    }

    public boolean isInteractive() {
        return availability() != BackendAvailability.UNAVAILABLE;
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        return value;
    }
}
