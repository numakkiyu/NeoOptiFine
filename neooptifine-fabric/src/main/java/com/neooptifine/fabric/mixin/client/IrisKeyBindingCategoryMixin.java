package com.neooptifine.fabric.mixin.client;

import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris")
abstract class IrisKeyBindingCategoryMixin {
    @ModifyArg(
        method = "onEarlyInitialize",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V"
        ),
        index = 3
    )
    private static String neooptifine$rewriteIrisKeyCategory(String originalCategoryKey) {
        return "iris.keybinds".equals(originalCategoryKey)
            ? NeoOptiFineLanguageKeys.KEY_CATEGORY
            : originalCategoryKey;
    }
}
