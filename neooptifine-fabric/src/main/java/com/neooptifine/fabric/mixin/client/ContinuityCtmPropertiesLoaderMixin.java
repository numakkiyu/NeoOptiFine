package com.neooptifine.fabric.mixin.client;

import java.io.InputStream;
import java.util.Properties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.pepperbell.continuity.client.resource.CtmPropertiesLoader", remap = false)
abstract class ContinuityCtmPropertiesLoaderMixin {
    private static final String OPTIFINE_CTM_PREFIX = "optifine/ctm/";
    private static final String MCPATCHER_CTM_PREFIX = "mcpatcher/ctm/";
    private static final String MCPATCHER_CTM_DIRECTORY = "mcpatcher/ctm";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    @Shadow(remap = false)
    protected abstract void load(Properties properties, ResourceLocation resourceId, PackResources pack, int packPriority);

    @Inject(
        method = "loadAll(Lnet/minecraft/server/packs/PackResources;I)V",
        at = @At("TAIL"),
        require = 0,
        remap = false
    )
    private void neooptifine$loadLegacyMcPatcherCtm(PackResources pack, int packPriority, CallbackInfo ci) {
        for (String namespace : pack.getNamespaces(PackType.CLIENT_RESOURCES)) {
            pack.listResources(PackType.CLIENT_RESOURCES, namespace, MCPATCHER_CTM_DIRECTORY, (resourceId, inputSupplier) -> {
                if (!resourceId.getPath().endsWith(".properties")) {
                    return;
                }

                ResourceLocation optifineId = asOptifinePath(resourceId);
                if (optifineId == null) {
                    return;
                }

                if (pack.getResource(PackType.CLIENT_RESOURCES, optifineId) != null) {
                    return;
                }

                try (InputStream stream = inputSupplier.get()) {
                    Properties properties = new Properties();
                    properties.load(stream);
                    load(properties, optifineId, pack, packPriority);
                } catch (Exception exception) {
                    LOGGER.log(
                        System.Logger.Level.WARNING,
                        "Unable to load legacy MCPatcher CTM properties from '" + resourceId + "' in pack '" + pack.packId() + "'.",
                        exception
                    );
                }
            });
        }
    }

    private static ResourceLocation asOptifinePath(ResourceLocation resourceId) {
        String path = resourceId.getPath();
        if (!path.startsWith(MCPATCHER_CTM_PREFIX)) {
            return null;
        }

        return resourceId.withPath(OPTIFINE_CTM_PREFIX + path.substring(MCPATCHER_CTM_PREFIX.length()));
    }
}
