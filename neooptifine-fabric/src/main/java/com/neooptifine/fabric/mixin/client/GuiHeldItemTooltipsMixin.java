package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiHeldItemTooltipsMixin {
    @Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
    private void neooptifine$skipHeldItemTooltipWhenDisabled(GuiGraphics guiGraphics, CallbackInfo callbackInfo) {
        if (!NeoOptiFineClientState.config().heldItemTooltipsEnabled()) {
            callbackInfo.cancel();
        }
    }
}
