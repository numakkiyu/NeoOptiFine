package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.lightmap.LightmapsManager", remap = false)
abstract class PolytoneLightmapsManagerMixin {
    @Inject(method = "process", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void neooptifine$gateCustomLightmaps(CallbackInfo ci) {
        if (!NeoOptiFineClientState.config().customColorsEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "maybeModifyLightTexture", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void neooptifine$skipLightmapMutation(CallbackInfoReturnable<Boolean> cir) {
        if (!NeoOptiFineClientState.config().customColorsEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
