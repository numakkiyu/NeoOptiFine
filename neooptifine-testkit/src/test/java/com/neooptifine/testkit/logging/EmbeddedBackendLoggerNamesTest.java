package com.neooptifine.testkit.logging;

import com.neooptifine.util.EmbeddedBackendLoggerNames;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class EmbeddedBackendLoggerNamesTest {
    @Test
    void prefixesEmbeddedBackendLoggers() {
        assertEquals("NeoOptiFine-Sodium", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("Sodium"));
        assertEquals(
            "NeoOptiFine-Sodium-GraphicsAdapterProbe",
            EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("Sodium-GraphicsAdapterProbe")
        );
        assertEquals(
            "NeoOptiFine-Sodium Extra Config",
            EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("Sodium Extra Config")
        );
        assertEquals("NeoOptiFine-Iris", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("Iris"));
        assertEquals("NeoOptiFine-bettergrass", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("bettergrass"));
        assertEquals("NeoOptiFine-CITResewn", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("CITResewn"));
        assertEquals("NeoOptiFine-FSB-Interop", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("FSB-Interop"));
    }

    @Test
    void leavesNonEmbeddedAndPrefixedNamesUnchanged() {
        assertEquals("Minecraft", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("Minecraft"));
        assertEquals("FabricLoader", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("FabricLoader"));
        assertEquals("NeoOptiFine-Sodium", EmbeddedBackendLoggerNames.rewriteDisplayLoggerName("NeoOptiFine-Sodium"));
    }
}
