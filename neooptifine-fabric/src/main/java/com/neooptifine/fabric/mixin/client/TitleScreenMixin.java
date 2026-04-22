package com.neooptifine.fabric.mixin.client;

import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TitleScreen.class)
abstract class TitleScreenMixin {
    @ModifyArg(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"
        ),
        index = 1
    )
    private String neooptifine$replaceVersionLine(String original) {
        if (original == null || !original.startsWith("Minecraft ")) {
            return original;
        }

        return I18n.get(
            NeoOptiFineLanguageKeys.TITLE_SCREEN_VERSION,
            SharedConstants.getCurrentVersion().getName()
        );
    }
}
