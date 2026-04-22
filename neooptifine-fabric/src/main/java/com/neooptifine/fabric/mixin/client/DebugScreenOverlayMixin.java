package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import java.util.List;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
abstract class DebugScreenOverlayMixin {
    @Inject(method = "getGameInformation", at = @At("RETURN"), cancellable = true)
    private void neooptifine$appendBuildSignature(CallbackInfoReturnable<List<String>> cir) {
        cir.setReturnValue(NeoOptiFineClientState.debugOverlay().appendGameInformation(net.minecraft.client.Minecraft.getInstance(), cir.getReturnValue()));
    }

    @Inject(method = "getSystemInformation", at = @At("RETURN"), cancellable = true)
    private void neooptifine$sanitizeSystemInformation(CallbackInfoReturnable<List<String>> cir) {
        cir.setReturnValue(NeoOptiFineClientState.debugOverlay().sanitizeSystemInformation(cir.getReturnValue()));
    }
}
