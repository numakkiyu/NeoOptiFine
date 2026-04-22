package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.color.ColorManager", remap = false)
abstract class PolytoneColorManagerMixin {
    @Inject(method = "process", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void neooptifine$gateCustomColors(CallbackInfo ci) {
        if (!NeoOptiFineClientState.config().customColorsEnabled()) {
            ci.cancel();
        }
    }
}
