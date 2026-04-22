package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.dynamiclights.SodiumDynamicLightBridge;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
    targets = {
        "me.jellysquid.mods.sodium.client.model.light.data.LightDataAccess",
        "net.caffeinemc.mods.sodium.client.model.light.data.LightDataAccess"
    },
    remap = false
)
abstract class SodiumLightDataAccessGetLightmapMixin {
    @Dynamic
    @Inject(method = "getLightmap", at = @At("RETURN"), require = 0, remap = false, cancellable = true)
    private static void neooptifine$applyDynamicLightmapToSodium(int word, CallbackInfoReturnable<Integer> cir) {
        BlockPos pos = SodiumDynamicLightBridge.CURRENT_POS.get();
        cir.setReturnValue(SodiumDynamicLightBridge.apply(pos, word, cir.getReturnValueI()));
    }
}
