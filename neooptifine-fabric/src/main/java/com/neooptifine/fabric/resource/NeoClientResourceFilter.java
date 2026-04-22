package com.neooptifine.fabric.resource;

import com.neooptifine.fabric.NeoOptiFineClientState;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class NeoClientResourceFilter {
    private static final String FONT_DEFINITION_PREFIX = "font/";
    private static final String FONT_TEXTURE_PREFIX = "textures/font/";
    private static final String OPTIFINE_CTM_PREFIX = "optifine/ctm/";
    private static final String MCPATCHER_CTM_PREFIX = "mcpatcher/ctm/";
    private static final String OPTIFINE_CTM_TEXTURE_PREFIX = "textures/optifine/ctm/";
    private static final String MCPATCHER_CTM_TEXTURE_PREFIX = "textures/mcpatcher/ctm/";

    private NeoClientResourceFilter() {
    }

    public static List<Resource> filterResourceStack(ResourceLocation location, List<Resource> resources) {
        if (!shouldFilterCustomFonts(location) || resources.isEmpty()) {
            return resources;
        }

        List<Resource> filtered = new ArrayList<>(resources.size());
        for (Resource resource : resources) {
            if (resource != null && resource.isBuiltin()) {
                filtered.add(resource);
            }
        }
        return List.copyOf(filtered);
    }

    public static Map<ResourceLocation, List<Resource>> filterResourceStacks(Map<ResourceLocation, List<Resource>> stacks) {
        if (stacks.isEmpty() || NeoOptiFineClientState.config().customFontsEnabled()) {
            return stacks;
        }

        Map<ResourceLocation, List<Resource>> filtered = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, List<Resource>> entry : stacks.entrySet()) {
            List<Resource> filteredStack = filterResourceStack(entry.getKey(), entry.getValue());
            if (!filteredStack.isEmpty()) {
                filtered.put(entry.getKey(), filteredStack);
            }
        }
        return Map.copyOf(filtered);
    }

    public static Map<ResourceLocation, Resource> flattenResourceStacks(Map<ResourceLocation, List<Resource>> stacks) {
        if (stacks.isEmpty()) {
            return Map.of();
        }

        Map<ResourceLocation, Resource> resources = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, List<Resource>> entry : stacks.entrySet()) {
            List<Resource> stack = entry.getValue();
            if (!stack.isEmpty()) {
                resources.put(entry.getKey(), stack.get(0));
            }
        }
        return Map.copyOf(resources);
    }

    public static ResourceLocation legacyConnectedTextureFallback(ResourceLocation location) {
        if (location == null) {
            return null;
        }

        String fallbackPath = legacyConnectedTextureFallbackPath(location.getPath());
        if (fallbackPath == null) {
            return null;
        }

        return location.withPath(fallbackPath);
    }

    public static String legacyConnectedTextureFallbackPath(String path) {
        if (path == null) {
            return null;
        }

        if (path.startsWith(OPTIFINE_CTM_PREFIX)) {
            return MCPATCHER_CTM_PREFIX + path.substring(OPTIFINE_CTM_PREFIX.length());
        }

        if (path.startsWith(OPTIFINE_CTM_TEXTURE_PREFIX)) {
            return MCPATCHER_CTM_TEXTURE_PREFIX + path.substring(OPTIFINE_CTM_TEXTURE_PREFIX.length());
        }

        return null;
    }

    public static ResourceLocation primaryConnectedTextureLocation(ResourceLocation legacyLocation) {
        if (legacyLocation == null) {
            return null;
        }

        String path = legacyLocation.getPath();
        if (!path.startsWith(MCPATCHER_CTM_PREFIX)) {
            if (!path.startsWith(MCPATCHER_CTM_TEXTURE_PREFIX)) {
                return null;
            }

            return legacyLocation.withPath(
                OPTIFINE_CTM_TEXTURE_PREFIX + path.substring(MCPATCHER_CTM_TEXTURE_PREFIX.length())
            );
        }

        return legacyLocation.withPath(OPTIFINE_CTM_PREFIX + path.substring(MCPATCHER_CTM_PREFIX.length()));
    }

    public static Map<ResourceLocation, List<Resource>> aliasLegacyConnectedTextureStacks(
        Map<ResourceLocation, List<Resource>> stacks
    ) {
        if (stacks.isEmpty()) {
            return Map.of();
        }

        Map<ResourceLocation, List<Resource>> remapped = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, List<Resource>> entry : stacks.entrySet()) {
            ResourceLocation remappedLocation = primaryConnectedTextureLocation(entry.getKey());
            ResourceLocation finalLocation = remappedLocation != null ? remappedLocation : entry.getKey();
            remapped.putIfAbsent(finalLocation, entry.getValue());
        }
        return Map.copyOf(remapped);
    }

    public static boolean isConnectedTexturePath(String path) {
        return path != null
            && (path.startsWith(OPTIFINE_CTM_PREFIX) || path.startsWith(OPTIFINE_CTM_TEXTURE_PREFIX));
    }

    public static boolean shouldFilterSingleResourceLookup(ResourceLocation location) {
        return shouldFilterCustomFonts(location)
            || (location != null && legacyConnectedTextureFallbackPath(location.getPath()) != null);
    }

    public static boolean shouldFilterListedResources(String path) {
        return isFontListingPath(path) || legacyConnectedTextureFallbackPath(path) != null;
    }

    private static boolean shouldFilterCustomFonts(ResourceLocation location) {
        return location != null
            && !NeoOptiFineClientState.config().customFontsEnabled()
            && isFontResource(location);
    }

    private static boolean isFontListingPath(String path) {
        return path != null
            && !NeoOptiFineClientState.config().customFontsEnabled()
            && (FONT_DEFINITION_PREFIX.startsWith(path)
                || FONT_TEXTURE_PREFIX.startsWith(path)
                || path.startsWith(FONT_DEFINITION_PREFIX)
                || path.startsWith(FONT_TEXTURE_PREFIX));
    }

    private static boolean isFontResource(ResourceLocation location) {
        String path = location.getPath();
        return path.startsWith(FONT_DEFINITION_PREFIX) || path.startsWith(FONT_TEXTURE_PREFIX);
    }
}
