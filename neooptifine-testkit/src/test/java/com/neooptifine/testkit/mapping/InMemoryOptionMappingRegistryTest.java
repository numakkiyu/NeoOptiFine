package com.neooptifine.testkit.mapping;

import com.neooptifine.mapping.InMemoryOptionMappingRegistry;
import com.neooptifine.mapping.InMemoryConfigMapper;
import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.mapping.ClassicOptionController;
import com.neooptifine.mapping.ConfigWriteResult;
import com.neooptifine.mapping.OptionMapping;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryOptionMappingRegistryTest {
    @Test
    void registeredMappingsCanBeFoundByClassicKey() {
        InMemoryOptionMappingRegistry registry = new InMemoryOptionMappingRegistry();
        OptionMapping mapping = new OptionMapping("performance.smart_culling", List.of("sodium.entity_culling"), "Phase 1 placeholder");

        registry.register(mapping);

        assertTrue(registry.findByClassicKey("performance.smart_culling").isPresent());
        assertEquals(1, registry.mappings().size());
    }

    @Test
    void configMapperCanFindRegisteredControllers() {
        AtomicBoolean value = new AtomicBoolean(true);
        InMemoryConfigMapper mapper = new InMemoryConfigMapper();
        mapper.register(
            new ClassicOptionController<>(
                "video.dynamic_fov",
                "neooptifine.option.dynamic_fov",
                "neooptifine",
                value::get,
                value::set,
                current -> !current,
                () -> BackendAvailability.AVAILABLE
            ),
            new OptionMapping("video.dynamic_fov", List.of("neooptifine.dynamic_fov"), "Neo runtime bridge")
        );

        assertTrue(mapper.find("video.dynamic_fov").isPresent());
        assertEquals(1, mapper.options().size());
        assertTrue(mapper.mapping("video.dynamic_fov").isPresent());
    }

    @Test
    void writeResultTracksDiagnostics() {
        AtomicBoolean value = new AtomicBoolean(true);
        InMemoryConfigMapper mapper = new InMemoryConfigMapper();
        mapper.register(new ClassicOptionController<>(
            "video.dynamic_fov",
            "neooptifine.option.dynamic_fov",
            "neooptifine",
            value::get,
            value::set,
            current -> !current,
            () -> BackendAvailability.AVAILABLE
        ));

        ConfigWriteResult<Boolean> result = mapper.write("video.dynamic_fov", false);

        assertTrue(result.applied());
        assertEquals(false, value.get());
        assertTrue(mapper.diagnostic("video.dynamic_fov").isPresent());
    }
}
