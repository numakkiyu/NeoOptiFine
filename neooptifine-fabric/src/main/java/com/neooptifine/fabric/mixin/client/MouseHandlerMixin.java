package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Redirect(
        method = "turnPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V")
    )
    private void neooptifine$scaleMouseTurn(LocalPlayer player, double yRot, double xRot) {
        Minecraft minecraft = Minecraft.getInstance();
        double scaledYRot = NeoOptiFineClientState.zoomController().applyMouseDelta(yRot, minecraft);
        double scaledXRot = NeoOptiFineClientState.zoomController().applyMouseDelta(xRot, minecraft);
        player.turn(scaledYRot, scaledXRot);
    }
}
