package com.neooptifine.fabric.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.texture.VariantTextureManager", remap = false)
abstract class PolytoneVariantTextureManagerMixin {
    @Inject(method = "process", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void neooptifine$disablePolytoneVariantTextures(CallbackInfo ci) {
        ci.cancel();
    }
}
