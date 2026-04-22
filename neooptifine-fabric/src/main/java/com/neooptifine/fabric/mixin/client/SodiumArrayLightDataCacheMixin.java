package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.dynamiclights.SodiumDynamicLightBridge;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
    targets = {
        "me.jellysquid.mods.sodium.client.model.light.data.ArrayLightDataCache",
        "net.caffeinemc.mods.sodium.client.model.light.data.ArrayLightDataCache"
    },
    remap = false
)
abstract class SodiumArrayLightDataCacheMixin {
    @Dynamic
    @Inject(method = "get(III)I", at = @At("HEAD"), require = 0, remap = false)
    private void neooptifine$rememberSodiumLightPosition(int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        SodiumDynamicLightBridge.CURRENT_POS.get().set(x, y, z);
    }
}
