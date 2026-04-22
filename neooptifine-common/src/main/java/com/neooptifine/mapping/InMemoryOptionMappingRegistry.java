package com.neooptifine.mapping;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryOptionMappingRegistry implements OptionMappingRegistry {
    private final Map<String, OptionMapping> mappings = new LinkedHashMap<>();

    @Override
    public void register(OptionMapping mapping) {
        mappings.put(mapping.classicKey(), mapping);
    }

    @Override
    public Optional<OptionMapping> findByClassicKey(String classicKey) {
        return Optional.ofNullable(mappings.get(classicKey));
    }

    @Override
    public Collection<OptionMapping> mappings() {
        return mappings.values();
    }
}
