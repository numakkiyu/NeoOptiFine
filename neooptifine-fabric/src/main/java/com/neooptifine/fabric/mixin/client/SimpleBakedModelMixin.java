package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.NeoOptiFineClientState;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleBakedModel.class)
abstract class SimpleBakedModelMixin {
    @Inject(method = "getQuads", at = @At("RETURN"), cancellable = true)
    private void neooptifine$applyNaturalTextures(
        BlockState state,
        Direction side,
        RandomSource random,
        CallbackInfoReturnable<List<BakedQuad>> cir
    ) {
        cir.setReturnValue(NeoOptiFineClientState.naturalTextures().transform(cir.getReturnValue(), state, random));
    }
}
