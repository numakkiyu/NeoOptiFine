package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.biome.BiomeEffectsManager", remap = false)
abstract class PolytoneBiomeEffectsManagerMixin {
    @Inject(method = "process", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void neooptifine$gateBiomeEffects(CallbackInfo ci) {
        if (!NeoOptiFineClientState.config().customColorsEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "doApply", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void neooptifine$skipBiomeApplyWhenDisabled(CallbackInfo ci) {
        if (!NeoOptiFineClientState.config().customColorsEnabled()) {
            ci.cancel();
        }
    }
}
