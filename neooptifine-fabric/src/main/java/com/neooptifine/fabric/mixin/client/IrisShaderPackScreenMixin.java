package com.neooptifine.fabric.mixin.client;

import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import java.lang.reflect.Method;
import java.net.URI;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.gui.screen.ShaderPackScreen")
abstract class IrisShaderPackScreenMixin extends Screen {
    @Unique
    private static final String NEOOPTIFINE$SHADER_DOWNLOAD_URL = "https://modrinth.com/discover/shaders";

    @Shadow
    @Final
    @Mutable
    private MutableComponent irisTextComponent;

    @Shadow
    @Mutable
    private MutableComponent developmentComponent;

    @Shadow
    private Button openFolderButton;

    @Shadow
    private boolean guiHidden;

    protected IrisShaderPackScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void neooptifine$rewriteFooter(Screen parent, CallbackInfo ci) {
        this.irisTextComponent = Component.literal(neooptifine$formatIrisFooter()).withStyle(ChatFormatting.GRAY);
        this.developmentComponent = null;
    }

    @Inject(method = "method_25426", at = @At("HEAD"))
    private void neooptifine$keepClassicUiVisible(CallbackInfo ci) {
        this.guiHidden = false;
    }

    @Inject(method = "method_25426", at = @At("TAIL"))
    private void neooptifine$addShaderDownloadButton(CallbackInfo ci) {
        if (this.openFolderButton == null) {
            return;
        }

        int rowY = this.height - 51;
        int leftX = this.width / 2 - 154;

        this.removeWidget(this.openFolderButton);
        this.openFolderButton = Button.builder(
            Component.translatable("options.iris.openShaderPackFolder"),
            button -> neooptifine$openShaderPackFolder()
        ).bounds(leftX, rowY, 104, 20).build();
        this.addRenderableWidget(this.openFolderButton);

        Button downloadButton = Button.builder(
            Component.translatable(NeoOptiFineLanguageKeys.BUTTON_SHADER_DOWNLOAD_SITE),
            button -> Util.getPlatform().openUri(NEOOPTIFINE$SHADER_DOWNLOAD_URL)
        ).bounds(leftX + 108, rowY, 44, 20).build();
        downloadButton.setTooltip(Tooltip.create(Component.translatable(NeoOptiFineLanguageKeys.TOOLTIP_SHADER_DOWNLOAD_SITE)));
        this.addRenderableWidget(downloadButton);

        String showGuiLabel = Component.translatable("options.iris.gui.show").getString();
        String hideGuiLabel = Component.translatable("options.iris.gui.hide").getString();
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button button) {
                String message = button.getMessage().getString();
                if (message.equals(showGuiLabel) || message.equals(hideGuiLabel)) {
                    this.removeWidget(button);
                    break;
                }
            }
        }
    }

    @Unique
    private static String neooptifine$formatIrisFooter() {
        String version = neooptifine$getIrisVersion();
        int mcMarker = version.indexOf("+mc");
        if (mcMarker >= 0) {
            return "Iris " + version.substring(0, mcMarker) + "+NeoOptiFine Next" + version.substring(mcMarker);
        }

        return "Iris " + version + "+NeoOptiFine Next";
    }

    @Unique
    private static void neooptifine$openShaderPackFolder() {
        URI directoryUri = neooptifine$getShaderPackDirectoryUri();
        if (directoryUri != null) {
            Util.getPlatform().openUri(directoryUri);
        }
    }

    @Unique
    private static URI neooptifine$getShaderPackDirectoryUri() {
        try {
            Class<?> irisClass = Class.forName("net.irisshaders.iris.Iris");
            Method managerGetter = irisClass.getMethod("getShaderpacksDirectoryManager");
            Object manager = managerGetter.invoke(null);
            Method uriGetter = manager.getClass().getMethod("getDirectoryUri");
            return (URI) uriGetter.invoke(manager);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    @Unique
    private static String neooptifine$getIrisVersion() {
        try {
            Class<?> irisClass = Class.forName("net.irisshaders.iris.Iris");
            Method versionGetter = irisClass.getMethod("getVersion");
            return (String) versionGetter.invoke(null);
        } catch (ReflectiveOperationException exception) {
            return "unknown";
        }
    }
}
