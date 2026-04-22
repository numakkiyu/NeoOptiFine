package com.neooptifine.testkit.mapping;

import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.mapping.ClassicOptionController;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClassicOptionControllerTest {
    @Test
    void cyclingControllerUpdatesTheBackedValue() {
        AtomicInteger value = new AtomicInteger(4);
        ClassicOptionController<Integer> controller = new ClassicOptionController<>(
            "video.render_distance",
            "neooptifine.option.render_distance",
            value::get,
            value::set,
            current -> current + 2,
            () -> BackendAvailability.AVAILABLE
        );

        controller.cycle();

        assertEquals(6, value.get());
    }

    @Test
    void unavailableControllerDoesNotWrite() {
        AtomicInteger value = new AtomicInteger(1);
        ClassicOptionController<Integer> controller = new ClassicOptionController<>(
            "video.dynamic_lights",
            "neooptifine.option.dynamic_lights",
            value::get,
            value::set,
            current -> 0,
            () -> BackendAvailability.UNAVAILABLE
        );

        controller.cycle();

        assertEquals(1, value.get());
    }
}
