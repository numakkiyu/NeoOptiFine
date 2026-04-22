package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.quality.bridge.ContinuityBridge;
import java.util.stream.Stream;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PackSelectionModel.class)
abstract class PackSelectionModelMixin {
    @Inject(method = {"getSelected", "getUnselected"}, at = @At("RETURN"), cancellable = true)
    private void neooptifine$hideManagedBuiltinPacks(CallbackInfoReturnable<Stream<PackSelectionModel.Entry>> cir) {
        Stream<PackSelectionModel.Entry> stream = cir.getReturnValue();
        if (stream == null) {
            return;
        }

        cir.setReturnValue(stream.filter(entry -> !ContinuityBridge.isManagedBuiltinPackId(entry.getId())));
    }
}
