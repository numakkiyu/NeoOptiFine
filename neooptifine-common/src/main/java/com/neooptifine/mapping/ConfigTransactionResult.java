package com.neooptifine.mapping;

import java.util.List;
import java.util.Objects;

public record ConfigTransactionResult(List<ConfigWriteResult<?>> writes, boolean success) {
    public ConfigTransactionResult {
        Objects.requireNonNull(writes, "writes");
        writes = List.copyOf(writes);
    }
}
