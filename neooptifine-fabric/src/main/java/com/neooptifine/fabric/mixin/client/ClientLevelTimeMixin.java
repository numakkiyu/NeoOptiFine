package com.neooptifine.fabric.mixin.client;

import com.neooptifine.config.TimeControlMode;
import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
abstract class ClientLevelTimeMixin {
    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void neooptifine$overrideWorldTime(CallbackInfoReturnable<Long> cir) {
        Level level = (Level) (Object) this;
        if (!level.isClientSide()) {
            return;
        }

        TimeControlMode mode = NeoOptiFineClientState.config().timeControlMode();
        if (mode == null || !mode.overridesWorldTime()) {
            return;
        }

        cir.setReturnValue(mode.fixedTime());
    }
}
