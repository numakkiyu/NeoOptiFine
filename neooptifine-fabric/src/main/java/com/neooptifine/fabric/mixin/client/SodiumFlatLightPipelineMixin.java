package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.dynamiclights.SodiumDynamicLightBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Pseudo
@Mixin(
    targets = {
        "me.jellysquid.mods.sodium.client.model.light.flat.FlatLightPipeline",
        "net.caffeinemc.mods.sodium.client.model.light.flat.FlatLightPipeline"
    },
    remap = false
)
abstract class SodiumFlatLightPipelineMixin {
    @Dynamic
    @Inject(
        method = "getOffsetLightmap",
        at = @At(value = "RETURN", ordinal = 1),
        require = 0,
        remap = false,
        locals = LocalCapture.CAPTURE_FAILHARD,
        cancellable = true
    )
    private void neooptifine$applyDynamicOffsetLightmap(
        BlockPos pos,
        Direction face,
        CallbackInfoReturnable<Integer> cir,
        int word,
        int adjacentWord
    ) {
        cir.setReturnValue(SodiumDynamicLightBridge.apply(pos, adjacentWord, cir.getReturnValueI()));
    }
}
