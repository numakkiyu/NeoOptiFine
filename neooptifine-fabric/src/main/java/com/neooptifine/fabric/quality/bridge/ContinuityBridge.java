package com.neooptifine.fabric.quality.bridge;

import com.neooptifine.mapping.BackendAvailability;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.repository.PackRepository;

public final class ContinuityBridge {
    private static final String MOD_ID = "continuity";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");
    private static final String DEFAULT_PACK_ID = "continuity:default";
    private static final String GLASS_PANE_CULLING_FIX_PACK_ID = "continuity:glass_pane_culling_fix";
    private static final List<String> BUILTIN_PACK_IDS = List.of(DEFAULT_PACK_ID, GLASS_PANE_CULLING_FIX_PACK_ID);

    private volatile Access access;
    private volatile boolean resolved;

    public BackendAvailability availability() {
        return access() != null ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public static boolean isManagedBuiltinPackId(String packId) {
        return packId != null && BUILTIN_PACK_IDS.contains(packId);
    }

    public boolean setConnectedTexturesEnabled(boolean enabled) {
        Access access = access();
        if (access == null) {
            return false;
        }

        return writeBoolean(access, access.connectedTexturesOption, enabled, "connected textures");
    }

    public boolean setEmissiveTexturesEnabled(boolean enabled) {
        Access access = access();
        if (access == null) {
            return false;
        }

        return writeBoolean(access, access.emissiveTexturesOption, enabled, "emissive textures");
    }

    public boolean syncBuiltinResourcePacks(Minecraft minecraft, boolean enabled) {
        if (minecraft == null) {
            return false;
        }

        Options options = minecraft.options;
        PackRepository repository = minecraft.getResourcePackRepository();
        if (options == null || repository == null) {
            return false;
        }

        List<String> resourcePacks = options.resourcePacks == null
            ? new ArrayList<>()
            : new ArrayList<>(options.resourcePacks);
        List<String> incompatibleResourcePacks = options.incompatibleResourcePacks == null
            ? new ArrayList<>()
            : new ArrayList<>(options.incompatibleResourcePacks);
        List<String> selectedPacks = new ArrayList<>(repository.getSelectedIds());
        List<String> activePackIds = readActiveResourcePackNames(minecraft.getResourceManager());

        boolean optionsChanged = resourcePacks.removeIf(BUILTIN_PACK_IDS::contains);
        optionsChanged |= incompatibleResourcePacks.removeIf(BUILTIN_PACK_IDS::contains);
        boolean activeStateSatisfied = builtinPackStateSatisfied(activePackIds, enabled);

        if (activeStateSatisfied) {
            if (optionsChanged) {
                options.resourcePacks = resourcePacks;
                options.incompatibleResourcePacks = incompatibleResourcePacks;
                options.save();
            }
            return false;
        }

        List<String> desiredSelectedPacks = syncSelectedPacks(selectedPacks, enabled);
        boolean selectedChanged = !sameIds(selectedPacks, desiredSelectedPacks);
        boolean reloadRequired = !activeStateSatisfied;
        if (!optionsChanged && !selectedChanged && !reloadRequired) {
            return false;
        }

        if (selectedChanged) {
            repository.reload();
            repository.setSelected(desiredSelectedPacks);
        }
        options.resourcePacks = resourcePacks;
        options.incompatibleResourcePacks = incompatibleResourcePacks;
        options.save();
        return selectedChanged || reloadRequired;
    }

    private static boolean builtinPackStateSatisfied(Collection<String> packIds, boolean enabled) {
        if (enabled) {
            return packIds.containsAll(BUILTIN_PACK_IDS);
        }

        for (String packId : BUILTIN_PACK_IDS) {
            if (packIds.contains(packId)) {
                return false;
            }
        }
        return true;
    }

    private static List<String> syncSelectedPacks(List<String> selectedPacks, boolean enabled) {
        List<String> desired = new ArrayList<>(selectedPacks);
        if (enabled) {
            int insertAt = insertionIndex(desired);
            for (String packId : BUILTIN_PACK_IDS) {
                if (desired.contains(packId)) {
                    continue;
                }
                desired.add(insertAt, packId);
                insertAt++;
            }
        } else {
            desired.removeIf(BUILTIN_PACK_IDS::contains);
        }
        return desired;
    }

    private static boolean sameIds(Collection<String> first, Collection<String> second) {
        return first.size() == second.size() && new ArrayList<>(first).equals(new ArrayList<>(second));
    }

    private boolean writeBoolean(Access access, Object option, boolean enabled, String featureName) {
        try {
            access.optionSet.invoke(option, enabled);
            access.save.invoke(access.configInstance);
            return true;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Continuity " + featureName + ".", exception);
            return false;
        }
    }

    private boolean readBoolean(Access access, Object option) {
        try {
            return Boolean.TRUE.equals(access.optionGet.invoke(option));
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Continuity boolean option state.", exception);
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
            Class<?> configClass = Class.forName("me.pepperbell.continuity.client.config.ContinuityConfig");
            Object configInstance = ReflectionBridgeSupport.findField(configClass, "INSTANCE").get(null);
            Object connectedTexturesOption = ReflectionBridgeSupport.findField(configClass, "connectedTextures").get(configInstance);
            Object emissiveTexturesOption = ReflectionBridgeSupport.findField(configClass, "emissiveTextures").get(configInstance);
            Method optionGet = ReflectionBridgeSupport.findMethod(connectedTexturesOption.getClass(), "get", 0);
            Method optionSet = ReflectionBridgeSupport.findMethod(connectedTexturesOption.getClass(), "set", 1);
            Method save = ReflectionBridgeSupport.findMethod(configClass, "save", 0);
            return new Access(configInstance, connectedTexturesOption, emissiveTexturesOption, optionGet, optionSet, save);
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to resolve Continuity bridge access.", exception);
            return null;
        }
    }

    private static List<String> readActiveResourcePackNames(ResourceManager resourceManager) {
        if (resourceManager == null) {
            return List.of();
        }

        try {
            Method streamResourcePacks = ReflectionBridgeSupport.findMethod(resourceManager.getClass(), "streamResourcePacks", 0);
            Object value = streamResourcePacks.invoke(resourceManager);
            if (!(value instanceof java.util.stream.Stream<?> stream)) {
                return List.of();
            }

            try (stream) {
                return stream
                    .map(ContinuityBridge::describePack)
                    .collect(Collectors.toList());
            }
        } catch (ReflectiveOperationException exception) {
            return List.of();
        }
    }

    private static String describePack(Object pack) {
        if (pack == null) {
            return "<null>";
        }

        try {
            Method packIdMethod = ReflectionBridgeSupport.findMethod(pack.getClass(), "packId", 0);
            Object packId = packIdMethod.invoke(pack);
            if (packId != null) {
                return packId.toString();
            }
        } catch (ReflectiveOperationException ignored) {
            //
        }

        try {
            Method nameMethod = ReflectionBridgeSupport.findMethod(pack.getClass(), "getName", 0);
            Object name = nameMethod.invoke(pack);
            if (name != null) {
                return name.toString();
            }
        } catch (ReflectiveOperationException ignored) {
            //
        }

        return pack.getClass().getName();
    }

    private static int insertionIndex(List<String> resourcePacks) {
        int insertAt = 0;
        while (insertAt < resourcePacks.size()) {
            String packId = resourcePacks.get(insertAt);
            if (!"vanilla".equals(packId) && !"fabric".equals(packId)) {
                break;
            }
            insertAt++;
        }

        return insertAt;
    }

    private record Access(
        Object configInstance,
        Object connectedTexturesOption,
        Object emissiveTexturesOption,
        Method optionGet,
        Method optionSet,
        Method save
    ) {
    }
}
