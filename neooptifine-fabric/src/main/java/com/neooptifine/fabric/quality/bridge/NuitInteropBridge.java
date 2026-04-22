package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

public final class NuitInteropBridge {
    private static final String MOD_ID = "nuit_interop";
    private static final String LEGACY_MOD_ID = "fsb-interop";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private volatile Access access;
    private volatile boolean resolved;

    public BackendAvailability availability() {
        return access() != null ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public boolean setInteroperabilityEnabled(boolean enabled) {
        Access access = access();
        if (access == null) {
            return false;
        }

        try {
            access.interoperabilityField.set(access.configInstance, enabled);
            access.writeChanges.invoke(access.configInstance);
            return true;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Nuit Interop compatibility state.", exception);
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
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID) && !FabricLoader.getInstance().isModLoaded(LEGACY_MOD_ID)) {
            return null;
        }

        try {
            return resolveModernAccess();
        } catch (ReflectiveOperationException exception) {
            try {
                return resolveLegacyAccess();
            } catch (ReflectiveOperationException legacyException) {
                LOGGER.log(System.Logger.Level.WARNING, "Unable to resolve Nuit Interop bridge access.", legacyException);
                return null;
            }
        }
    }

    private static Access resolveModernAccess() throws ReflectiveOperationException {
        Class<?> configClass = Class.forName("me.flashyreese.mods.nuit_interop.config.NuitInteropConfig");
        Object configInstance = ReflectionBridgeSupport.findField(configClass, "INSTANCE").get(null);
        Field interoperabilityField = ReflectionBridgeSupport.findField(configClass, "interoperability");
        Method writeChanges = ReflectionBridgeSupport.findMethod(configClass, "writeChanges", 0);
        return new Access(configInstance, interoperabilityField, writeChanges);
    }

    private static Access resolveLegacyAccess() throws ReflectiveOperationException {
        Class<?> configClass = Class.forName("me.flashyreese.mods.fabricskyboxes_interop.client.config.FSBInteropConfig");
        Object configInstance = ReflectionBridgeSupport.findField(configClass, "INSTANCE").get(null);
        Field interoperabilityField = ReflectionBridgeSupport.findField(configClass, "interoperability");
        Method writeChanges = ReflectionBridgeSupport.findMethod(configClass, "writeChanges", 0);
        return new Access(configInstance, interoperabilityField, writeChanges);
    }

    private record Access(Object configInstance, Field interoperabilityField, Method writeChanges) {
    }
}
