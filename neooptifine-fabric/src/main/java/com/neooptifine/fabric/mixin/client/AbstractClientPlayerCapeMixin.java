package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
abstract class AbstractClientPlayerCapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void neooptifine$overrideCapeTexture(CallbackInfoReturnable<PlayerSkin> cir) {
        if (!NeoOptiFineClientState.config().capeEnabled()) {
            return;
        }

        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        ResourceLocation capeTexture = NeoOptiFineClientState.capeManager().getCapeTexture(player);
        if (capeTexture == null) {
            return;
        }

        PlayerSkin skin = cir.getReturnValue();
        ResourceLocation elytraTexture = NeoOptiFineClientState.capeManager().getElytraTexture(player);
        cir.setReturnValue(new PlayerSkin(
            skin.texture(),
            skin.textureUrl(),
            capeTexture,
            elytraTexture != null ? elytraTexture : skin.elytraTexture(),
            skin.model(),
            skin.secure()
        ));
    }
}
