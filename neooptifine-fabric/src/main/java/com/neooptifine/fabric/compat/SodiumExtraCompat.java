package com.neooptifine.fabric.compat;

import com.neooptifine.mapping.BackendAvailability;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

public final class SodiumExtraCompat {
    private static final String MOD_ID = "sodium-extra";
    private static final String CLIENT_MOD_CLASS_NAME = "me.flashyreese.mods.sodiumextra.client.SodiumExtraClientMod";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private SodiumExtraCompat() {
    }

    public static boolean isAvailable() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID) && hasClass(CLIENT_MOD_CLASS_NAME);
    }

    public static BackendAvailability availability() {
        return isAvailable() ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public static BackendAvailability availability(String mixinOptionKey) {
        return isFeatureEnabled(mixinOptionKey) ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public static boolean getBoolean(String sectionField, String optionField, boolean fallbackValue) {
        try {
            return Boolean.TRUE.equals(readOptionValue(sectionField, optionField));
        } catch (ReflectiveOperationException | ClassCastException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Sodium Extra boolean option.", exception);
            return fallbackValue;
        }
    }

    public static int getInt(String sectionField, String optionField, int fallbackValue) {
        try {
            Object value = readOptionValue(sectionField, optionField);
            return value instanceof Number number ? number.intValue() : fallbackValue;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Sodium Extra numeric option.", exception);
            return fallbackValue;
        }
    }

    public static void setBoolean(String sectionField, String optionField, boolean value) {
        writeOptionValue(sectionField, optionField, value);
    }

    public static void setInt(String sectionField, String optionField, int value) {
        writeOptionValue(sectionField, optionField, value);
    }

    public static boolean getMapBoolean(String sectionField, String mapField, String entryKey, boolean fallbackValue) {
        if (!isAvailable()) {
            return fallbackValue;
        }

        ResourceLocation resourceLocation = ResourceLocation.tryParse(entryKey);
        if (resourceLocation == null) {
            return fallbackValue;
        }

        try {
            Object mapValue = readOptionValue(sectionField, mapField);
            if (!(mapValue instanceof Map<?, ?> map)) {
                return fallbackValue;
            }

            Object value = map.get(resourceLocation);
            return value instanceof Boolean bool ? bool : fallbackValue;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Sodium Extra mapped option.", exception);
            return fallbackValue;
        }
    }

    public static void setMapBoolean(String sectionField, String mapField, String entryKey, boolean value) {
        if (!isAvailable()) {
            return;
        }

        ResourceLocation resourceLocation = ResourceLocation.tryParse(entryKey);
        if (resourceLocation == null) {
            return;
        }

        try {
            Object options = getOptionsInstance();
            Object section = getPublicField(options.getClass(), sectionField).get(options);
            Object mapValue = getPublicField(section.getClass(), mapField).get(section);
            if (!(mapValue instanceof Map<?, ?> rawMap)) {
                return;
            }

            @SuppressWarnings("unchecked")
            Map<Object, Object> mutableMap = (Map<Object, Object>) rawMap;
            mutableMap.put(resourceLocation, value);
            Method writeChanges = options.getClass().getMethod("writeChanges");
            writeChanges.invoke(options);
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Sodium Extra mapped option.", exception);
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
            Method writeChanges = options.getClass().getMethod("writeChanges");
            writeChanges.invoke(options);
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Sodium Extra option.", exception);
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

    private static boolean isFeatureEnabled(String mixinOptionKey) {
        if (!isAvailable()) {
            return false;
        }

        try {
            Class<?> clientModClass = Class.forName(CLIENT_MOD_CLASS_NAME);
            Method mixinConfigMethod = clientModClass.getMethod("mixinConfig");
            Object mixinConfig = mixinConfigMethod.invoke(null);
            Method getOptionsMethod = mixinConfig.getClass().getMethod("getOptions");
            Object optionsObject = getOptionsMethod.invoke(mixinConfig);
            if (!(optionsObject instanceof Map<?, ?> optionsMap)) {
                return false;
            }

            Object option = optionsMap.get(mixinOptionKey);
            if (option == null) {
                return false;
            }

            Method isEnabledMethod = option.getClass().getMethod("isEnabled");
            return Boolean.TRUE.equals(isEnabledMethod.invoke(option));
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to inspect Sodium Extra mixin availability.", exception);
            return false;
        }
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
}
