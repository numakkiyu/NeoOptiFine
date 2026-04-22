package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void neooptifine$applyClassicZoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Double> cir) {
        if (!useFovSetting) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        cir.setReturnValue(NeoOptiFineClientState.zoomController().applyFov(cir.getReturnValue(), minecraft));
    }
}
