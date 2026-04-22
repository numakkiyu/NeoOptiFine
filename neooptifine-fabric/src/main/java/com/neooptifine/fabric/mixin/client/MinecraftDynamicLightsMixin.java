package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftDynamicLightsMixin {
    @Inject(method = "updateLevelInEngines", at = @At("HEAD"))
    private void neooptifine$clearTrackedDynamicLightsOnLevelSwap(ClientLevel level, CallbackInfo ci) {
        NeoOptiFineClientState.dynamicLights().onWorldChanged();
    }
}
