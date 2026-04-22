package com.neooptifine.mapping;

public interface ConfigTransaction extends AutoCloseable {
    <T> ConfigTransaction stage(String optionId, T value);

    ConfigTransactionResult commit();

    boolean committed();

    @Override
    void close();
}
