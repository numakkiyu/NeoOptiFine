package com.neooptifine.fabric.compat;

import com.neooptifine.mapping.BackendAvailability;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

public final class SodiumCompat {
    private static final String MOD_ID = "sodium";
    private static final String CLIENT_MOD_CLASS_NAME = "me.jellysquid.mods.sodium.client.SodiumClientMod";
    private static final String OPTIONS_CLASS_NAME = "me.jellysquid.mods.sodium.client.gui.SodiumGameOptions";
    private static final String GRAPHICS_QUALITY_CLASS_NAME = "me.jellysquid.mods.sodium.client.gui.SodiumGameOptions$GraphicsQuality";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private SodiumCompat() {
    }

    public static boolean isAvailable() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID) && hasClass(CLIENT_MOD_CLASS_NAME);
    }

    public static BackendAvailability availability() {
        return isAvailable() ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public static boolean getBoolean(String sectionField, String optionField, boolean fallbackValue) {
        try {
            Object value = readOptionValue(sectionField, optionField);
            return value instanceof Boolean raw ? raw : fallbackValue;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Sodium boolean option.", exception);
            return fallbackValue;
        }
    }

    public static void setBoolean(String sectionField, String optionField, boolean value) {
        writeOptionValue(sectionField, optionField, value);
    }

    public static GraphicsQualityValue getGraphicsQuality(
        String sectionField,
        String optionField,
        GraphicsQualityValue fallbackValue
    ) {
        try {
            Object value = readOptionValue(sectionField, optionField);
            return value instanceof Enum<?> raw ? GraphicsQualityValue.valueOf(raw.name()) : fallbackValue;
        } catch (IllegalArgumentException | ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Sodium graphics quality option.", exception);
            return fallbackValue;
        }
    }

    public static void setGraphicsQuality(String sectionField, String optionField, GraphicsQualityValue value) {
        if (!isAvailable()) {
            return;
        }

        try {
            Class<?> enumClass = Class.forName(GRAPHICS_QUALITY_CLASS_NAME);
            Object targetValue = Enum.valueOf(enumClass.asSubclass(Enum.class), value.name());
            writeOptionValue(sectionField, optionField, targetValue);
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Sodium graphics quality option.", exception);
        }
    }

    private static Object readOptionValue(String sectionField, String optionField) throws ReflectiveOperationException {
        Object section = getSection(sectionField);
        return getPublicField(section.getClass(), optionField).get(section);
    }

    private static void writeOptionValue(String sectionField, String optionField, Object value) {
        if (!isAvailable()) {
            return;
        }

        try {
            Object options = getOptionsInstance();
            Object section = getPublicField(options.getClass(), sectionField).get(options);
            getPublicField(section.getClass(), optionField).set(section, value);
            writeToDisk(options);
        } catch (ReflectiveOperationException | IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Sodium option.", exception);
        }
    }

    private static Object getSection(String sectionField) throws ReflectiveOperationException {
        Object options = getOptionsInstance();
        return getPublicField(options.getClass(), sectionField).get(options);
    }

    private static Object getOptionsInstance() throws ReflectiveOperationException {
        Class<?> clientModClass = Class.forName(CLIENT_MOD_CLASS_NAME);
        Method optionsMethod = clientModClass.getMethod("options");
        return optionsMethod.invoke(null);
    }

    private static void writeToDisk(Object options) throws ReflectiveOperationException, IOException {
        Class<?> optionsClass = Class.forName(OPTIONS_CLASS_NAME);
        Method writeToDisk = optionsClass.getMethod("writeToDisk", optionsClass);
        writeToDisk.invoke(null, options);
    }

    private static Field getPublicField(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getField(name);
        field.setAccessible(true);
        return field;
    }

    private static boolean hasClass(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    public enum GraphicsQualityValue {
        DEFAULT,
        FAST,
        FANCY;

        public GraphicsQualityValue next() {
            return switch (this) {
                case DEFAULT -> FAST;
                case FAST -> FANCY;
                case FANCY -> DEFAULT;
            };
        }
    }
}
