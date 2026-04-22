package com.neooptifine.mapping;

import java.util.Collection;
import java.util.Optional;

public interface OptionMappingRegistry {
    void register(OptionMapping mapping);

    Optional<OptionMapping> findByClassicKey(String classicKey);

    Collection<OptionMapping> mappings();
}
