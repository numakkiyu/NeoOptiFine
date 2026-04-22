package com.neooptifine.fabric;

import com.neooptifine.fabric.compat.IrisCompat;
import com.neooptifine.fabric.ui.CapeScreen;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.util.NeoOptiFineBuildInfo;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.SkinCustomizationScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import org.lwjgl.glfw.GLFW;

public final class NeoOptiFineFabricClient implements ClientModInitializer {
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    @Override
    public void onInitializeClient() {
        IrisCompat.ensureStableDefaults();
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(NeoOptiFineClientState.naturalTextures());
        NeoOptiFineClientState.qualityService().syncRoutesFromConfig();
        KeyMapping zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            NeoOptiFineLanguageKeys.KEY_ZOOM,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            NeoOptiFineLanguageKeys.KEY_CATEGORY
        ));
        IrisCompat.unifyKeyBindingCategory();
        NeoOptiFineClientState.zoomController().bind(zoomKey);
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            NeoOptiFineClientState.debugOverlay().onTickStart();
            IrisCompat.syncUnifiedKeyBindingCategory(client);
            IrisCompat.ensureCurrentShaderCompatibleGraphicsMode();
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            NeoOptiFineClientState.debugOverlay().onTickEnd();
            NeoOptiFineClientState.zoomController().sync(client);
            NeoOptiFineClientState.dynamicLights().tickClient(client);
            NeoOptiFineClientState.voidParticles().tickClient(client);
            NeoOptiFineClientState.antialiasing().sync(client);
            NeoOptiFineClientState.textureQuality().sync(client);
            NeoOptiFineClientState.qualityService().sync(client);
        });
        WorldRenderEvents.START.register(context ->
            NeoOptiFineClientState.dynamicLights().updateAll(context.worldRenderer())
        );
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) ->
            NeoOptiFineClientState.debugOverlay().render(guiGraphics, net.minecraft.client.Minecraft.getInstance(), NeoOptiFineClientState.config())
        );
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof SkinCustomizationScreen)) {
                return;
            }

            for (AbstractWidget widget : Screens.getButtons(screen)) {
                if (CommonComponents.GUI_DONE.getString().equals(widget.getMessage().getString())) {
                    widget.setY(scaledHeight / 6 + 144);
                }
            }

            Screens.getButtons(screen).add(
                Button.builder(Component.translatable(NeoOptiFineLanguageKeys.OPTION_OPTIFINE_CAPE).copy().append("..."), ignored ->
                    client.setScreen(new CapeScreen(screen))
                ).bounds((scaledWidth - 200) / 2, scaledHeight / 6 + 120, 200, 20).build()
            );
        });
        LOGGER.log(
            System.Logger.Level.INFO,
            "NeoOptiFine " + NeoOptiFineBuildInfo.minecraftVersion() + " client runtime initialized."
        );
    }
}
