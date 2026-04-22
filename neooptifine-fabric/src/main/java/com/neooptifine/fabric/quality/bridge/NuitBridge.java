package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

public final class NuitBridge {
    private static final String MOD_ID = "nuit";
    private static final String LEGACY_MOD_ID = "fabricskyboxes";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private volatile Access access;
    private volatile boolean resolved;

    public BackendAvailability availability() {
        return access() != null ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public boolean setCustomSkyEnabled(boolean enabled) {
        Access access = access();
        if (access == null) {
            return false;
        }

        try {
            Object config = access.configMethod.invoke(null);
            Object generalSettings = access.generalSettingsField.get(config);
            access.enableField.set(generalSettings, enabled);
            access.save.invoke(config);

            Object skyboxManager = access.skyboxManagerInstance.invoke(null);
            access.skyboxManagerSetEnabled.invoke(skyboxManager, enabled);
            return true;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Nuit custom sky state.", exception);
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
                LOGGER.log(System.Logger.Level.WARNING, "Unable to resolve Nuit bridge access.", legacyException);
                return null;
            }
        }
    }

    private static Access resolveModernAccess() throws ReflectiveOperationException {
        Class<?> nuitClientClass = Class.forName("me.flashyreese.mods.nuit.NuitClient");
        Method configMethod = ReflectionBridgeSupport.findMethod(nuitClientClass, "config", 0);
        Object config = configMethod.invoke(null);
        Field generalSettingsField = ReflectionBridgeSupport.findField(config.getClass(), "generalSettings");
        Object generalSettings = generalSettingsField.get(config);
        Field enableField = ReflectionBridgeSupport.findField(generalSettings.getClass(), "enable");
        Method save = ReflectionBridgeSupport.findMethod(config.getClass(), "save", 0);

        Class<?> skyboxManagerClass = Class.forName("me.flashyreese.mods.nuit.SkyboxManager");
        Method skyboxManagerInstance = ReflectionBridgeSupport.findMethod(skyboxManagerClass, "getInstance", 0);
        Method skyboxManagerSetEnabled = ReflectionBridgeSupport.findMethod(skyboxManagerClass, "setEnabled", 1);
        return new Access(configMethod, generalSettingsField, enableField, save, skyboxManagerInstance, skyboxManagerSetEnabled);
    }

    private static Access resolveLegacyAccess() throws ReflectiveOperationException {
        Class<?> clientClass = Class.forName("io.github.amerebagatelle.fabricskyboxes.FabricSkyBoxesClient");
        Method configMethod = ReflectionBridgeSupport.findMethod(clientClass, "config", 0);
        Object config = configMethod.invoke(null);
        Field generalSettingsField = ReflectionBridgeSupport.findField(config.getClass(), "generalSettings");
        Object generalSettings = generalSettingsField.get(config);
        Field enableField = ReflectionBridgeSupport.findField(generalSettings.getClass(), "enable");
        Method save = ReflectionBridgeSupport.findMethod(config.getClass(), "save", 0);

        Class<?> skyboxManagerClass = Class.forName("io.github.amerebagatelle.fabricskyboxes.SkyboxManager");
        Method skyboxManagerInstance = ReflectionBridgeSupport.findMethod(skyboxManagerClass, "getInstance", 0);
        Method skyboxManagerSetEnabled = ReflectionBridgeSupport.findMethod(skyboxManagerClass, "setEnabled", 1);
        return new Access(configMethod, generalSettingsField, enableField, save, skyboxManagerInstance, skyboxManagerSetEnabled);
    }

    private record Access(
        Method configMethod,
        Field generalSettingsField,
        Field enableField,
        Method save,
        Method skyboxManagerInstance,
        Method skyboxManagerSetEnabled
    ) {
    }
}
