package com.neooptifine.mapping;

public interface ConfigBridge {
    String backendName();

    BackendAvailability availability();

    boolean supports(String backendKey);
}
