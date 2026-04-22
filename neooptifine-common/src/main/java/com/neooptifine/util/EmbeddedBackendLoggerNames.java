package com.neooptifine.util;

import java.util.List;
import java.util.Locale;

public final class EmbeddedBackendLoggerNames {
    private static final String NEO_PREFIX = "NeoOptiFine-";
    private static final List<String> EMBEDDED_LOGGER_ROOTS = List.of(
        "sodium",
        "sodium extra",
        "iris",
        "bettergrass",
        "bettergrassify",
        "continuity",
        "indium",
        "citresewn",
        "optigui",
        "polytone",
        "nuit",
        "nuit interop",
        "nuit-interop",
        "fabricskyboxes",
        "fsb-interop"
    );

    private EmbeddedBackendLoggerNames() {
    }

    public static String rewriteDisplayLoggerName(String loggerName) {
        if (loggerName == null || loggerName.isBlank() || loggerName.startsWith(NEO_PREFIX)) {
            return loggerName;
        }

        String normalized = loggerName.toLowerCase(Locale.ROOT);
        for (String root : EMBEDDED_LOGGER_ROOTS) {
            if (matchesRoot(normalized, root)) {
                return NEO_PREFIX + loggerName;
            }
        }

        return loggerName;
    }

    private static boolean matchesRoot(String normalizedLoggerName, String root) {
        return normalizedLoggerName.equals(root)
            || normalizedLoggerName.startsWith(root + "-")
            || normalizedLoggerName.startsWith(root + " ")
            || normalizedLoggerName.startsWith(root + ".");
    }
}
