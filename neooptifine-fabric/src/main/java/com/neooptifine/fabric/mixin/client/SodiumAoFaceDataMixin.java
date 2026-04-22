package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.util.AmbientOcclusionStrength;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
    targets = {
        "me.jellysquid.mods.sodium.client.model.light.smooth.AoFaceData",
        "net.caffeinemc.mods.sodium.client.model.light.smooth.AoFaceData"
    },
    remap = false
)
abstract class SodiumAoFaceDataMixin {
    @Shadow
    @Final
    private float[] ao;

    @Dynamic
    @Inject(method = "initLightData", at = @At("RETURN"), require = 0, remap = false)
    private void neooptifine$applySmoothLightingStrength(CallbackInfo ci) {
        AmbientOcclusionStrength.apply(this.ao, NeoOptiFineClientState.config().smoothLightingLevel());
    }
}
