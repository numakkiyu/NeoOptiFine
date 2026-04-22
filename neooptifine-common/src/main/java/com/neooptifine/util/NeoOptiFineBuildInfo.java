package com.neooptifine.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class NeoOptiFineBuildInfo {
    private static final String RESOURCE_PATH = "/neooptifine.properties";
    private static final Properties PROPERTIES = loadProperties();

    private NeoOptiFineBuildInfo() {
    }

    public static String minecraftVersion() {
        return PROPERTIES.getProperty("minecraftVersion", "unknown");
    }

    public static String javaVersion() {
        return PROPERTIES.getProperty("javaVersion", "unknown");
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream inputStream = NeoOptiFineBuildInfo.class.getResourceAsStream(RESOURCE_PATH)) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException ignored) {
            // Keep lightweight fallbacks for UI/log presentation.
        }

        return properties;
    }
}
