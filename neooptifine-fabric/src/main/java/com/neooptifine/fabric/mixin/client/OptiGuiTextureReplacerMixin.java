package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "opekope2.optigui.internal.TextureReplacer", remap = false)
abstract class OptiGuiTextureReplacerMixin {
    @Inject(method = "replaceTexture", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void neooptifine$gateCustomGui(ResourceLocation texture, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!NeoOptiFineClientState.config().customGuiEnabled()) {
            cir.setReturnValue(texture);
        }
    }
}
