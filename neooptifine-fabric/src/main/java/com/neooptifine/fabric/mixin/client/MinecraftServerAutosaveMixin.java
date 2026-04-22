package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoAutosaveController;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerAutosaveMixin {
    @Inject(method = "computeNextAutosaveInterval", at = @At("RETURN"), cancellable = true)
    private void neooptifine$overrideAutosaveInterval(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(NeoAutosaveController.currentIntervalTicks());
    }
}
