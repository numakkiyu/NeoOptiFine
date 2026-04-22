package com.neooptifine.fabric.quality;

import com.mojang.blaze3d.systems.RenderSystem;
import com.neooptifine.config.MipmapSamplingMode;
import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.mapping.BackendAvailability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import org.lwjgl.opengl.EXTTextureFilterAnisotropic;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

public final class NeoTextureQualityController {
    private static final int[] ANISOTROPY_VALUES = {1, 2, 4, 8, 16};

    private MipmapSamplingMode appliedSamplingMode;
    private int appliedAnisotropy = Integer.MIN_VALUE;
    private int appliedMipmapLevels = Integer.MIN_VALUE;

    public BackendAvailability anisotropyAvailability() {
        return isAnisotropySupported() ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public int anisotropicFilteringLevel() {
        return NeoOptiFineClientState.config().anisotropicFilteringLevel();
    }

    public void setAnisotropicFilteringLevel(int level) {
        NeoOptiFineClientState.config().setAnisotropicFilteringLevel(clampAnisotropy(level));
        NeoOptiFineClientState.saveConfig();
    }

    public int nextAnisotropicFilteringLevel(int current) {
        int clamped = clampAnisotropy(current);
        for (int index = 0; index < ANISOTROPY_VALUES.length; index++) {
            if (ANISOTROPY_VALUES[index] == clamped) {
                return ANISOTROPY_VALUES[(index + 1) % ANISOTROPY_VALUES.length];
            }
        }
        return ANISOTROPY_VALUES[0];
    }

    public void sync(Minecraft minecraft) {
        if (minecraft == null) {
            return;
        }

        MipmapSamplingMode samplingMode = NeoOptiFineClientState.config().mipmapSamplingMode();
        int anisotropy = clampAnisotropy(NeoOptiFineClientState.config().anisotropicFilteringLevel());
        int mipmapLevels = minecraft.options.mipmapLevels().get();
        if (samplingMode == appliedSamplingMode && anisotropy == appliedAnisotropy && mipmapLevels == appliedMipmapLevels) {
            return;
        }

        appliedSamplingMode = samplingMode;
        appliedAnisotropy = anisotropy;
        appliedMipmapLevels = mipmapLevels;

        if (RenderSystem.isOnRenderThreadOrInit()) {
            applyTextureState(minecraft.getTextureManager(), samplingMode, anisotropy, mipmapLevels > 0);
        } else {
            RenderSystem.recordRenderCall(() ->
                applyTextureState(minecraft.getTextureManager(), samplingMode, anisotropy, mipmapLevels > 0)
            );
        }
    }

    private static void applyTextureState(
        TextureManager textureManager,
        MipmapSamplingMode samplingMode,
        int anisotropy,
        boolean mipmapEnabled
    ) {
        applyToTexture(textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS), samplingMode, anisotropy, mipmapEnabled);
        applyToTexture(textureManager.getTexture(TextureAtlas.LOCATION_PARTICLES), samplingMode, 1, mipmapEnabled);
    }

    private static void applyToTexture(
        AbstractTexture texture,
        MipmapSamplingMode samplingMode,
        int anisotropy,
        boolean mipmapEnabled
    ) {
        if (texture == null) {
            return;
        }

        boolean blur = samplingMode != MipmapSamplingMode.NEAREST;
        texture.setFilter(blur, mipmapEnabled);
        texture.bind();
        GL11.glTexParameteri(
            GL11.GL_TEXTURE_2D,
            GL11.GL_TEXTURE_MIN_FILTER,
            switch (samplingMode) {
                case NEAREST -> mipmapEnabled ? GL11.GL_NEAREST_MIPMAP_NEAREST : GL11.GL_NEAREST;
                case DEFAULT, LINEAR -> mipmapEnabled ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_LINEAR;
            }
        );
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, blur ? GL11.GL_LINEAR : GL11.GL_NEAREST);

        if (isAnisotropySupported()) {
            float max = GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT);
            float target = Math.min(max, Math.max(1.0F, anisotropy));
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D, EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT, target);
        }
    }

    public static boolean isAnisotropySupported() {
        return GL.getCapabilities() != null && GL.getCapabilities().GL_EXT_texture_filter_anisotropic;
    }

    private static int clampAnisotropy(int value) {
        int best = ANISOTROPY_VALUES[0];
        for (int candidate : ANISOTROPY_VALUES) {
            best = candidate;
            if (value <= candidate) {
                break;
            }
        }
        return best;
    }
}
