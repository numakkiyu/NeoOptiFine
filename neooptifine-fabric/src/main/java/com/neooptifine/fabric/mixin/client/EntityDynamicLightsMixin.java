package com.neooptifine.fabric.mixin.client;

import com.neooptifine.dynamiclights.DynamicLightsMode;
import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.dynamiclights.NeoDynamicLightsRuntime;
import com.neooptifine.fabric.dynamiclights.NeoTrackedDynamicLightSource;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Portions of this source-tracking mixin are adapted from SodiumDynamicLights (MIT).
 */
@Mixin(Entity.class)
abstract class EntityDynamicLightsMixin implements NeoTrackedDynamicLightSource {
    @Shadow public abstract double getX();
    @Shadow public abstract double getY();
    @Shadow public abstract double getZ();
    @Shadow public abstract Level level();
    @Shadow public abstract boolean isRemoved();
    @Shadow public abstract float getBbHeight();

    @Unique
    private int neooptifine$dynamicLightLuminance;
    @Unique
    private int neooptifine$lastDynamicLightLuminance;
    @Unique
    private long neooptifine$lastDynamicLightUpdate;
    @Unique
    private double neooptifine$previousDynamicLightX;
    @Unique
    private double neooptifine$previousDynamicLightY;
    @Unique
    private double neooptifine$previousDynamicLightZ;
    @Unique
    private boolean neooptifine$dynamicLightEnabled;
    @Unique
    private LongOpenHashSet neooptifine$trackedSections = new LongOpenHashSet();

    @Inject(method = "tick", at = @At("TAIL"))
    private void neooptifine$updateDynamicLights(CallbackInfo ci) {
        if (!level().isClientSide()) {
            return;
        }

        if (isRemoved()) {
            neooptifine$setDynamicLightEnabled(false);
            return;
        }

        neooptifine$dynamicLightTick();
        NeoOptiFineClientState.dynamicLights().updateTracking(this);
    }

    @Inject(method = "discard", at = @At("HEAD"))
    private void neooptifine$discardDynamicLightSource(CallbackInfo ci) {
        if (level().isClientSide()) {
            neooptifine$setDynamicLightEnabled(false);
        }
    }

    @Inject(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At("HEAD"))
    private void neooptifine$removeDynamicLightSource(Entity.RemovalReason reason, CallbackInfo ci) {
        if (level().isClientSide()) {
            neooptifine$setDynamicLightEnabled(false);
        }
    }

    @Inject(method = "setRemoved(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At("HEAD"))
    private void neooptifine$setRemovedDynamicLightSource(Entity.RemovalReason reason, CallbackInfo ci) {
        if (level().isClientSide()) {
            neooptifine$setDynamicLightEnabled(false);
        }
    }

    @Inject(method = "onClientRemoval", at = @At("HEAD"))
    private void neooptifine$clientRemoveDynamicLightSource(CallbackInfo ci) {
        if (level().isClientSide()) {
            neooptifine$setDynamicLightEnabled(false);
        }
    }

    @Override
    public double neooptifine$getDynamicLightX() {
        return getX();
    }

    @Override
    public double neooptifine$getDynamicLightY() {
        return getY() + (getBbHeight() * 0.5D);
    }

    @Override
    public double neooptifine$getDynamicLightZ() {
        return getZ();
    }

    @Override
    public Level neooptifine$getDynamicLightLevel() {
        return level();
    }

    @Override
    public int neooptifine$getLuminance() {
        return neooptifine$dynamicLightLuminance;
    }

    @Override
    public void neooptifine$dynamicLightTick() {
        neooptifine$dynamicLightLuminance = NeoDynamicLightsRuntime.resolveEntityLuminance((Entity) (Object) this);
    }

    @Override
    public void neooptifine$resetDynamicLight() {
        neooptifine$lastDynamicLightLuminance = 0;
        neooptifine$dynamicLightLuminance = 0;
    }

    @Override
    public boolean neooptifine$isDynamicLightEnabled() {
        return neooptifine$dynamicLightEnabled;
    }

    @Override
    public void neooptifine$setDynamicLightEnabled(boolean enabled) {
        if (neooptifine$dynamicLightEnabled == enabled) {
            return;
        }

        neooptifine$dynamicLightEnabled = enabled;
        if (enabled) {
            NeoOptiFineClientState.dynamicLights().addLightSource(this);
        } else {
            NeoOptiFineClientState.dynamicLights().removeLightSource(this);
        }
    }

    @Override
    public boolean neooptifine$shouldUpdateDynamicLight() {
        DynamicLightsMode mode = NeoOptiFineClientState.dynamicLights().mode();
        if (mode == DynamicLightsMode.OFF) {
            return false;
        }
        if (mode == DynamicLightsMode.FAST) {
            long now = System.currentTimeMillis();
            if (now < neooptifine$lastDynamicLightUpdate + NeoDynamicLightsRuntime.getFastUpdateDelayMs()) {
                return false;
            }
            neooptifine$lastDynamicLightUpdate = now;
        }
        return true;
    }

    @Override
    public boolean neooptifine$updateDynamicLight(LevelRenderer renderer) {
        if (!neooptifine$shouldUpdateDynamicLight()) {
            return false;
        }

        double dynamicX = neooptifine$getDynamicLightX();
        double dynamicY = neooptifine$getDynamicLightY();
        double dynamicZ = neooptifine$getDynamicLightZ();
        int luminance = neooptifine$getLuminance();

        if (Math.abs(dynamicX - neooptifine$previousDynamicLightX) <= 0.1D
            && Math.abs(dynamicY - neooptifine$previousDynamicLightY) <= 0.1D
            && Math.abs(dynamicZ - neooptifine$previousDynamicLightZ) <= 0.1D
            && luminance == neooptifine$lastDynamicLightLuminance) {
            return false;
        }

        neooptifine$previousDynamicLightX = dynamicX;
        neooptifine$previousDynamicLightY = dynamicY;
        neooptifine$previousDynamicLightZ = dynamicZ;
        neooptifine$lastDynamicLightLuminance = luminance;

        LongOpenHashSet nextSections = luminance > 0
            ? NeoDynamicLightsRuntime.collectAffectedSections(dynamicX, dynamicY, dynamicZ)
            : new LongOpenHashSet();
        LongOpenHashSet dirtySections = new LongOpenHashSet(neooptifine$trackedSections);
        dirtySections.addAll(nextSections);
        NeoDynamicLightsRuntime.scheduleTrackedSections(renderer, dirtySections);
        neooptifine$trackedSections = nextSections;
        return true;
    }

    @Override
    public void neooptifine$scheduleTrackedSectionsRebuild(LevelRenderer renderer) {
        NeoDynamicLightsRuntime.scheduleTrackedSections(renderer, neooptifine$trackedSections);
    }

    @Override
    public void neooptifine$clearTrackedSections() {
        neooptifine$trackedSections = new LongOpenHashSet();
    }
}
