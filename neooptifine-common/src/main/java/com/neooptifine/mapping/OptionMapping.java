package com.neooptifine.mapping;

import java.util.List;
import java.util.Objects;

public record OptionMapping(String classicKey, List<String> backendKeys, String note) {
    public OptionMapping {
        Objects.requireNonNull(classicKey, "classicKey");
        Objects.requireNonNull(backendKeys, "backendKeys");
        Objects.requireNonNull(note, "note");

        if (classicKey.isBlank()) {
            throw new IllegalArgumentException("classicKey must not be blank");
        }
    }
}
