package com.neooptifine.util;

import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class EmbeddedBackendModIds {
    private static final Set<String> HIDDEN_MOD_IDS = Set.of(
        "sodium",
        "sodium-extra",
        "iris",
        "bettergrass",
        "continuity",
        "indium",
        "citresewn",
        "citresewn-defaults",
        "optigui",
        "optigui-screen-api",
        "optigui-screen-nbt",
        "polytone",
        "fabric-language-kotlin",
        "nuit",
        "nuit_interop",
        "fabricskyboxes",
        "fsb-interop"
    );
    private static final List<String> HIDDEN_DEBUG_TOKENS = List.of(
        "sodium",
        "[iris]",
        "bettergrassify",
        "continuity",
        "indium",
        "cit resewn",
        "optigui",
        "polytone",
        "nuit",
        "fabricskyboxes",
        "fsb interop"
    );
    private static final List<String> HIDDEN_DEBUG_PREFIXES = List.of(
        "geometry pool:",
        "transfer queue:",
        "chunk builder:",
        "chunk queues:",
        "[fabric] active renderer:"
    );

    private EmbeddedBackendModIds() {
    }

    public static Set<String> hiddenModIds() {
        return HIDDEN_MOD_IDS;
    }

    public static boolean shouldHideMod(String modId) {
        return modId != null && HIDDEN_MOD_IDS.contains(modId.toLowerCase(Locale.ROOT));
    }

    public static boolean shouldHideDebugLine(String line) {
        if (line == null || line.isBlank()) {
            return false;
        }

        String normalized = line.toLowerCase(Locale.ROOT);
        for (String prefix : HIDDEN_DEBUG_PREFIXES) {
            if (normalized.startsWith(prefix)) {
                return true;
            }
        }

        for (String token : HIDDEN_DEBUG_TOKENS) {
            if (normalized.contains(token)) {
                return true;
            }
        }

        return false;
    }
}
