package com.neooptifine.fabric.mixin.client;

import com.neooptifine.fabric.FabricClassicUiNavigator;
import java.util.function.Supplier;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(OptionsScreen.class)
abstract class OptionsScreenMixin extends Screen {
    @Shadow
    @Final
    private Options options;

    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Redirect(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/OptionsScreen;openScreenButton(Lnet/minecraft/network/chat/Component;Ljava/util/function/Supplier;)Lnet/minecraft/client/gui/components/Button;",
            ordinal = 2
        )
    )
    private Button neooptifine$replaceVideoSettingsRoute(
        OptionsScreen instance,
        Component message,
        Supplier<Screen> supplier
    ) {
        return Button.builder(
            message,
            button -> FabricClassicUiNavigator.openVideoSettings((Screen) (Object) instance, this.options)
        ).build();
    }
}
