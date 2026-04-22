package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

public final class CitResewnBridge {
    private static final String MOD_ID = "citresewn";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private volatile Access access;
    private volatile boolean resolved;

    public BackendAvailability availability() {
        return access() != null ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public boolean setEnabled(boolean enabled) {
        Access access = access();
        if (access == null) {
            return false;
        }

        try {
            access.enabledField.setBoolean(access.configInstance, enabled);
            access.write.invoke(access.configInstance);
            return true;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update CIT Resewn enabled state.", exception);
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
            Class<?> configClass = Class.forName("shcm.shsupercm.fabric.citresewn.config.CITResewnConfig");
            Object configInstance = ReflectionBridgeSupport.findField(configClass, "INSTANCE").get(null);
            Field enabledField = ReflectionBridgeSupport.findField(configClass, "enabled");
            Method write = ReflectionBridgeSupport.findMethod(configClass, "write", 0);
            return new Access(configInstance, enabledField, write);
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to resolve CIT Resewn bridge access.", exception);
            return null;
        }
    }

    private record Access(
        Object configInstance,
        Field enabledField,
        Method write
    ) {
    }
}
