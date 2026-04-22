package com.neooptifine.fabric.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import com.neooptifine.fabric.mixin.client.ParticleEngineAccessor;

final class NeoVoidParticle extends TextureSheetParticle {
    private static final ResourceLocation VOID_PARTICLE_SPRITE = new ResourceLocation("minecraft", "generic_0");

    NeoVoidParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd);
        float shade = 0.18F + this.random.nextFloat() * 0.08F;
        this.rCol = shade;
        this.gCol = shade;
        this.bCol = shade + 0.02F;
        this.alpha = 0.55F + this.random.nextFloat() * 0.2F;
        this.hasPhysics = false;
        this.friction = 0.98F;
        this.gravity = 0.0F;
        this.setSize(0.02F, 0.02F);
        this.quadSize *= 0.45F + this.random.nextFloat() * 0.35F;
        this.lifetime = 24 + this.random.nextInt(40);

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.particleEngine != null) {
            TextureAtlasSprite sprite = ((ParticleEngineAccessor) minecraft.particleEngine)
                .neooptifine$getTextureAtlas()
                .getSprite(VOID_PARTICLE_SPRITE);
            if (sprite != null) {
                this.setSprite(sprite);
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        this.move(this.xd, this.yd, this.zd);
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;
    }
}
