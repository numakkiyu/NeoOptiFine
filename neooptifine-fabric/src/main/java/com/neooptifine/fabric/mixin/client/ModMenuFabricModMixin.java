package com.neooptifine.fabric.mixin.client;

import com.neooptifine.util.EmbeddedBackendModIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.terraformersmc.modmenu.util.mod.fabric.FabricMod")
abstract class ModMenuFabricModMixin {
    @Shadow
    public abstract String getId();

    @Inject(method = "getParent", at = @At("HEAD"), cancellable = true)
    private void neooptifine$assignEmbeddedBackendParent(CallbackInfoReturnable<String> cir) {
        if (EmbeddedBackendModIds.shouldHideMod(getId())) {
            cir.setReturnValue("neooptifine");
        }
    }

    @Inject(method = "isHidden", at = @At("HEAD"), cancellable = true)
    private void neooptifine$hideEmbeddedBackends(CallbackInfoReturnable<Boolean> cir) {
        if (EmbeddedBackendModIds.shouldHideMod(getId())) {
            cir.setReturnValue(true);
        }
    }
}
