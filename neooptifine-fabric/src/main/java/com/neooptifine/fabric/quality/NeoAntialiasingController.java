package com.neooptifine.fabric.quality;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.compat.IrisCompat;
import com.neooptifine.fabric.mixin.client.GameRendererEffectAccessor;
import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.quality.AntialiasingMode;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;

public final class NeoAntialiasingController {
    private static final System.Logger LOGGER = System.getLogger("neooptifine");
    private static final ResourceLocation FXAA_EFFECT = new ResourceLocation("minecraft", "shaders/post/fxaa.json");
    private static final ResourceLocation ANTIALIAS_EFFECT = new ResourceLocation("minecraft", "shaders/post/antialias.json");
    private static final Set<String> OWN_EFFECTS = Set.of(FXAA_EFFECT.toString(), ANTIALIAS_EFFECT.toString());

    public BackendAvailability availability(Minecraft minecraft) {
        if (minecraft == null || minecraft.gameRenderer == null) {
            return BackendAvailability.OPTIONAL;
        }

        return IrisCompat.areShadersEnabled() ? BackendAvailability.OPTIONAL : BackendAvailability.AVAILABLE;
    }

    public void sync(Minecraft minecraft) {
        if (minecraft == null || minecraft.gameRenderer == null) {
            return;
        }

        GameRenderer gameRenderer = minecraft.gameRenderer;
        ResourceLocation desiredEffect = desiredEffect(NeoOptiFineClientState.config().antialiasingMode(), minecraft);
        PostChain currentEffect = gameRenderer.currentEffect();
        String currentName = currentEffect != null ? currentEffect.getName() : "";
        boolean ownEffectLoaded = OWN_EFFECTS.contains(currentName);

        if (desiredEffect == null) {
            if (ownEffectLoaded) {
                gameRenderer.shutdownEffect();
            }
            return;
        }

        if (currentEffect != null && !ownEffectLoaded) {
            return;
        }

        if (desiredEffect.toString().equals(currentName)) {
            return;
        }

        gameRenderer.shutdownEffect();
        try {
            ((GameRendererEffectAccessor) gameRenderer).neooptifine$loadEffect(desiredEffect);
        } catch (RuntimeException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to load NeoOptiFine antialiasing post effect.", exception);
        }
    }

    private static ResourceLocation desiredEffect(AntialiasingMode mode, Minecraft minecraft) {
        if (mode == null || mode == AntialiasingMode.OFF || IrisCompat.areShadersEnabled()) {
            return null;
        }

        return switch (mode) {
            case MSAA_2X, MSAA_4X, MSAA_6X -> FXAA_EFFECT;
            case MSAA_8X, MSAA_12X, MSAA_16X -> ANTIALIAS_EFFECT;
            case OFF -> null;
        };
    }
}
