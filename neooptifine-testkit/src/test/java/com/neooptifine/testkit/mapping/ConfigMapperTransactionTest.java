package com.neooptifine.testkit.mapping;

import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.mapping.ClassicOptionController;
import com.neooptifine.mapping.ConfigDiagnostic;
import com.neooptifine.mapping.ConfigTransaction;
import com.neooptifine.mapping.ConfigTransactionResult;
import com.neooptifine.mapping.InMemoryConfigMapper;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigMapperTransactionTest {
    @Test
    void failedTransactionRollsBackPreviouslyAppliedWrites() {
        AtomicInteger renderDistance = new AtomicInteger(12);
        AtomicInteger guiScale = new AtomicInteger(2);

        InMemoryConfigMapper mapper = new InMemoryConfigMapper();
        mapper.register(new ClassicOptionController<>(
            "video.render_distance",
            "neooptifine.option.render_distance",
            "minecraft",
            renderDistance::get,
            renderDistance::set,
            current -> current + 2,
            () -> BackendAvailability.AVAILABLE
        ));
        mapper.register(new ClassicOptionController<>(
            "video.gui_scale",
            "neooptifine.option.gui_scale",
            "minecraft",
            guiScale::get,
            value -> {
                if (value == 4) {
                    throw new IllegalStateException("boom");
                }
                guiScale.set(value);
            },
            current -> current + 1,
            () -> BackendAvailability.AVAILABLE
        ));

        try (ConfigTransaction transaction = mapper.beginTransaction("ui-reset")) {
            transaction.stage("video.render_distance", 16);
            transaction.stage("video.gui_scale", 4);
            ConfigTransactionResult result = transaction.commit();

            assertFalse(result.success());
        }

        assertEquals(12, renderDistance.get());
        assertEquals(2, guiScale.get());
        assertTrue(mapper.diagnostic("video.gui_scale").isPresent());
        ConfigDiagnostic renderDistanceDiagnostic = mapper.diagnostic("video.render_distance").orElseThrow();
        assertTrue(renderDistanceDiagnostic.rolledBack());
        assertEquals("Rolled back after transaction failure.", renderDistanceDiagnostic.message());
        assertEquals(12, renderDistanceDiagnostic.currentValue());
    }

    @Test
    void failedCommitDoesNotWriteClosedWithoutCommitDiagnostic() {
        AtomicInteger renderDistance = new AtomicInteger(12);
        AtomicInteger guiScale = new AtomicInteger(2);

        InMemoryConfigMapper mapper = new InMemoryConfigMapper();
        mapper.register(new ClassicOptionController<>(
            "video.render_distance",
            "neooptifine.option.render_distance",
            "minecraft",
            renderDistance::get,
            renderDistance::set,
            current -> current + 2,
            () -> BackendAvailability.AVAILABLE
        ));
        mapper.register(new ClassicOptionController<>(
            "video.gui_scale",
            "neooptifine.option.gui_scale",
            "minecraft",
            guiScale::get,
            value -> {
                throw new IllegalStateException("boom");
            },
            current -> current + 1,
            () -> BackendAvailability.AVAILABLE
        ));

        try (ConfigTransaction transaction = mapper.beginTransaction("failing-commit")) {
            transaction.stage("video.render_distance", 16);
            transaction.stage("video.gui_scale", 4);
            ConfigTransactionResult result = transaction.commit();
            assertFalse(result.success());
        }

        assertTrue(mapper.diagnostic("transaction:" + "failing-commit".hashCode()).isEmpty());
        assertNotNull(mapper.diagnostic("video.gui_scale").orElseThrow().error());
    }
}
