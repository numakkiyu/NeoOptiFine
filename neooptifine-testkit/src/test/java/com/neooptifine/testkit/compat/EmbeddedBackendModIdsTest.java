package com.neooptifine.testkit.compat;

import com.neooptifine.util.EmbeddedBackendModIds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmbeddedBackendModIdsTest {
    @Test
    void knownEmbeddedAndCarrierModsAreHiddenFromUnifiedLists() {
        assertTrue(EmbeddedBackendModIds.shouldHideMod("sodium"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("sodium-extra"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("iris"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("bettergrass"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("continuity"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("indium"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("citresewn"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("citresewn-defaults"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("optigui"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("fabric-language-kotlin"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("optigui-screen-api"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("optigui-screen-nbt"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("polytone"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("nuit"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("nuit_interop"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("fabricskyboxes"));
        assertTrue(EmbeddedBackendModIds.shouldHideMod("fsb-interop"));
        assertFalse(EmbeddedBackendModIds.shouldHideMod("neooptifine"));
    }

    @Test
    void debugLinesForEmbeddedBackendsAreFiltered() {
        assertTrue(EmbeddedBackendModIds.shouldHideDebugLine("[Iris] Current pack: Example"));
        assertTrue(EmbeddedBackendModIds.shouldHideDebugLine("Geometry Pool: 16/16"));
        assertTrue(EmbeddedBackendModIds.shouldHideDebugLine("Continuity cache: warm"));
        assertTrue(EmbeddedBackendModIds.shouldHideDebugLine("Indium renderer bridge active"));
        assertFalse(EmbeddedBackendModIds.shouldHideDebugLine("Minecraft 1.20.4"));
    }
}
