package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.util.AmbientOcclusionStrength;
import java.util.BitSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.block.ModelBlockRenderer$AmbientOcclusionFace")
abstract class ModelBlockRendererAmbientOcclusionFaceMixin {
    @Shadow
    @Final
    private float[] brightness;

    @Inject(method = "calculate", at = @At("RETURN"))
    private void neooptifine$applySmoothLightingStrength(
        BlockAndTintGetter level,
        BlockState state,
        BlockPos pos,
        Direction direction,
        float[] shape,
        BitSet flags,
        boolean shadeDirection,
        CallbackInfo ci
    ) {
        AmbientOcclusionStrength.apply(this.brightness, NeoOptiFineClientState.config().smoothLightingLevel());
    }
}
