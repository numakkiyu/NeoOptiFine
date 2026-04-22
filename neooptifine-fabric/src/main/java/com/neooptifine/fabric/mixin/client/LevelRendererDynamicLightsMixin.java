package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.LevelRenderer.class)
abstract class LevelRendererDynamicLightsMixin {
    @Inject(
        method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void neooptifine$applyDynamicBlockLight(
        BlockAndTintGetter level,
        BlockPos pos,
        CallbackInfoReturnable<Integer> cir
    ) {
        cir.setReturnValue(NeoOptiFineClientState.dynamicLights().applyBlockLight(pos, cir.getReturnValue()));
    }

    @Inject(
        method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void neooptifine$applyDynamicBlockStateLight(
        BlockAndTintGetter level,
        BlockState state,
        BlockPos pos,
        CallbackInfoReturnable<Integer> cir
    ) {
        cir.setReturnValue(NeoOptiFineClientState.dynamicLights().applyBlockLight(pos, cir.getReturnValue()));
    }
}
