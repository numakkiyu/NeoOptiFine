package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.resource.NeoClientResourceFilter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPackResourceManager.class)
abstract class MultiPackResourceManagerMixin {
    @Shadow
    public abstract List<Resource> getResourceStack(ResourceLocation location);

    @Shadow
    public abstract Map<ResourceLocation, List<Resource>> listResourceStacks(
        String path,
        Predicate<ResourceLocation> filter
    );

    @Inject(method = "getResource", at = @At("RETURN"), cancellable = true)
    private void neooptifine$filterCustomFontResource(
        ResourceLocation location,
        CallbackInfoReturnable<Optional<Resource>> cir
    ) {
        if (!NeoClientResourceFilter.shouldFilterSingleResourceLookup(location)) {
            return;
        }

        List<Resource> filteredStack = NeoClientResourceFilter.filterResourceStack(location, getResourceStack(location));
        if (filteredStack.isEmpty()) {
            ResourceLocation fallbackLocation = NeoClientResourceFilter.legacyConnectedTextureFallback(location);
            if (fallbackLocation != null) {
                filteredStack = NeoClientResourceFilter.filterResourceStack(fallbackLocation, getResourceStack(fallbackLocation));
            }
        }
        if (!filteredStack.isEmpty() || cir.getReturnValue().isEmpty()) {
            cir.setReturnValue(filteredStack.isEmpty() ? Optional.empty() : Optional.of(filteredStack.get(0)));
        }
    }

    @Inject(method = "getResourceStack", at = @At("RETURN"), cancellable = true)
    private void neooptifine$filterCustomFontStack(
        ResourceLocation location,
        CallbackInfoReturnable<List<Resource>> cir
    ) {
        if (!NeoClientResourceFilter.shouldFilterSingleResourceLookup(location)) {
            return;
        }

        List<Resource> filteredStack = NeoClientResourceFilter.filterResourceStack(location, cir.getReturnValue());
        if (filteredStack.isEmpty()) {
            ResourceLocation fallbackLocation = NeoClientResourceFilter.legacyConnectedTextureFallback(location);
            if (fallbackLocation != null) {
                filteredStack = NeoClientResourceFilter.filterResourceStack(fallbackLocation, getResourceStack(fallbackLocation));
            }
        }
        cir.setReturnValue(filteredStack);
    }

    @Inject(method = "listResources", at = @At("RETURN"), cancellable = true)
    private void neooptifine$filterCustomFontResources(
        String path,
        Predicate<ResourceLocation> filter,
        CallbackInfoReturnable<Map<ResourceLocation, Resource>> cir
    ) {
        if (!NeoClientResourceFilter.shouldFilterListedResources(path)) {
            return;
        }

        Map<ResourceLocation, Resource> current = cir.getReturnValue();
        if (NeoClientResourceFilter.legacyConnectedTextureFallbackPath(path) != null && !current.isEmpty()) {
            return;
        }

        Map<ResourceLocation, List<Resource>> filteredStacks;
        if (NeoClientResourceFilter.legacyConnectedTextureFallbackPath(path) != null) {
            filteredStacks = neooptifine$legacyConnectedTextureStacks(path, filter);
        } else {
            filteredStacks = NeoClientResourceFilter.filterResourceStacks(listResourceStacks(path, filter));
        }
        cir.setReturnValue(NeoClientResourceFilter.flattenResourceStacks(filteredStacks));
    }

    @Inject(method = "listResourceStacks", at = @At("RETURN"), cancellable = true)
    private void neooptifine$filterCustomFontResourceStacks(
        String path,
        Predicate<ResourceLocation> filter,
        CallbackInfoReturnable<Map<ResourceLocation, List<Resource>>> cir
    ) {
        if (!NeoClientResourceFilter.shouldFilterListedResources(path)) {
            return;
        }

        Map<ResourceLocation, List<Resource>> filteredStacks = NeoClientResourceFilter.filterResourceStacks(cir.getReturnValue());
        if (filteredStacks.isEmpty() && NeoClientResourceFilter.legacyConnectedTextureFallbackPath(path) != null) {
            filteredStacks = neooptifine$legacyConnectedTextureStacks(path, filter);
        }
        cir.setReturnValue(filteredStacks);
    }

    private Map<ResourceLocation, List<Resource>> neooptifine$legacyConnectedTextureStacks(
        String path,
        Predicate<ResourceLocation> filter
    ) {
        String fallbackPath = NeoClientResourceFilter.legacyConnectedTextureFallbackPath(path);
        if (fallbackPath == null) {
            return Map.of();
        }

        Predicate<ResourceLocation> legacyFilter = legacyLocation -> {
            ResourceLocation primaryLocation = NeoClientResourceFilter.primaryConnectedTextureLocation(legacyLocation);
            return primaryLocation != null && filter.test(primaryLocation);
        };
        Map<ResourceLocation, List<Resource>> fallbackStacks = listResourceStacks(fallbackPath, legacyFilter);
        return NeoClientResourceFilter.aliasLegacyConnectedTextureStacks(
            NeoClientResourceFilter.filterResourceStacks(fallbackStacks)
        );
    }
}
