package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.quality.BetterGrassMode;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

public final class BetterGrassifyBridge {
    private static final String MOD_ID = "bettergrass";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private volatile Access access;
    private volatile boolean resolved;

    public BackendAvailability availability() {
        return access() != null ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public boolean setBetterGrassMode(BetterGrassMode mode) {
        if (mode == null) {
            return false;
        }

        Access access = access();
        if (access == null) {
            return false;
        }

        try {
            Object config = access.load.invoke(null);
            Object carrierMode = Enum.valueOf(
                (Class) access.betterGrassModeClass.asSubclass(Enum.class),
                mode.name()
            );
            access.betterGrassModeField.set(config, carrierMode);
            access.save.invoke(null, config);
            return true;
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update BetterGrassify better grass mode.", exception);
            return false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public boolean setBetterSnowEnabled(boolean enabled) {
        Access access = access();
        if (access == null) {
            return false;
        }

        try {
            Object config = access.load.invoke(null);
            Object carrierMode = Enum.valueOf(
                (Class) access.betterSnowModeClass.asSubclass(Enum.class),
                enabled ? "OPTIFINE" : "OFF"
            );
            access.betterSnowModeField.set(config, carrierMode);
            access.save.invoke(null, config);
            return true;
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update BetterGrassify better snow mode.", exception);
            return false;
        }
    }

    private Access access() {
        if (resolved) {
            return access;
        }

        synchronized (this) {
            if (!resolved) {
                access = resolveAccess();
                resolved = true;
            }
        }

        return access;
    }

    private static Access resolveAccess() {
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) {
            return null;
        }

        try {
            Class<?> configClass = Class.forName("dev.ultimatchamp.bettergrass.config.BetterGrassifyConfig");
            Method load = ReflectionBridgeSupport.findMethod(configClass, "load", 0);
            Method save = ReflectionBridgeSupport.findMethod(configClass, "save", 1);
            Field betterGrassModeField = ReflectionBridgeSupport.findField(configClass, "betterGrassMode");
            Field betterSnowModeField = ReflectionBridgeSupport.findField(configClass, "betterSnowMode");
            @SuppressWarnings("unchecked")
            Class<? extends Enum<?>> betterGrassModeClass =
                (Class<? extends Enum<?>>) betterGrassModeField.getType().asSubclass(Enum.class);
            @SuppressWarnings("unchecked")
            Class<? extends Enum<?>> betterSnowModeClass =
                (Class<? extends Enum<?>>) betterSnowModeField.getType().asSubclass(Enum.class);
            return new Access(
                load,
                save,
                betterGrassModeField,
                betterSnowModeField,
                betterGrassModeClass,
                betterSnowModeClass
            );
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to resolve BetterGrassify bridge access.", exception);
            return null;
        }
    }

    private record Access(
        Method load,
        Method save,
        Field betterGrassModeField,
        Field betterSnowModeField,
        Class<? extends Enum<?>> betterGrassModeClass,
        Class<? extends Enum<?>> betterSnowModeClass
    ) {
    }
}
