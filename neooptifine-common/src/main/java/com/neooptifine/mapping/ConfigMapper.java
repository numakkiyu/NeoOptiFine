package com.neooptifine.mapping;

import java.util.Collection;
import java.util.Optional;

public interface ConfigMapper {
    void register(ClassicOptionController<?> controller);

    void register(ClassicOptionController<?> controller, OptionMapping mapping);

    Optional<ClassicOptionController<?>> find(String optionId);

    Collection<ClassicOptionController<?>> options();

    Optional<OptionMapping> mapping(String optionId);

    Collection<OptionMapping> mappings();

    <T> ConfigWriteResult<T> write(String optionId, T value);

    ConfigWriteResult<?> cycle(String optionId);

    ConfigTransaction beginTransaction(String description);

    Optional<ConfigDiagnostic> diagnostic(String optionId);

    Collection<ConfigDiagnostic> diagnostics();
}
