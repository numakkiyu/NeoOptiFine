package com.neooptifine.fabric.mixin.client;

import com.neooptifine.config.ScreenshotSize;
import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.NeoScreenshotController;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerScreenshotMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(
        method = "keyPress",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Screenshot;grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V"
        ),
        cancellable = true
    )
    private void neooptifine$captureLargeScreenshot(
        long windowPointer,
        int key,
        int scanCode,
        int action,
        int modifiers,
        CallbackInfo ci
    ) {
        ScreenshotSize screenshotSize = NeoOptiFineClientState.config().screenshotSize();
        if (screenshotSize == null || screenshotSize.scale() <= 1) {
            return;
        }

        NeoScreenshotController.captureScaledScreenshot(this.minecraft, screenshotSize);
        ci.cancel();
    }
}
