package com.neooptifine.fabric.dynamiclights;

import com.neooptifine.dynamiclights.DynamicLightsMode;
import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.mixin.client.LevelRendererAccessor;
import com.neooptifine.mapping.BackendAvailability;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Portions of this runtime are adapted from SodiumDynamicLights (MIT) and
 * folded into NeoOptiFine's embedded dynamic lights path.
 */
public final class NeoDynamicLightsRuntime {
    private static final int TORCH_LIGHT_LEVEL = 14;
    private static final int REDSTONE_TORCH_LIGHT_LEVEL = 7;
    private static final double MAX_RADIUS = 7.75D;
    private static final double MAX_RADIUS_SQUARED = MAX_RADIUS * MAX_RADIUS;
    private static final long FAST_UPDATE_DELAY_MS = 100L;
    private static final long GLOBAL_UPDATE_INTERVAL_MS = 50L;

    private final Set<NeoTrackedDynamicLightSource> lightSources = new HashSet<>();
    private final ReentrantReadWriteLock lightSourcesLock = new ReentrantReadWriteLock();
    private long lastUpdate = System.currentTimeMillis();
    private int lastUpdateCount;

    public BackendAvailability availability() {
        return BackendAvailability.AVAILABLE;
    }

    public DynamicLightsMode mode() {
        return NeoOptiFineClientState.config().dynamicLightsMode();
    }

    public void setMode(DynamicLightsMode mode) {
        NeoOptiFineClientState.config().setDynamicLightsMode(mode);
        NeoOptiFineClientState.saveConfig();
        if (mode == DynamicLightsMode.OFF) {
            clearLightSources();
        }
    }

    public void tickClient(Minecraft minecraft) {
        if (minecraft == null || minecraft.level == null || minecraft.player == null || mode() == DynamicLightsMode.OFF) {
            clearLightSources();
        }
    }

    public void updateAll(LevelRenderer renderer) {
        if (renderer == null || mode() == DynamicLightsMode.OFF) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now < lastUpdate + GLOBAL_UPDATE_INTERVAL_MS) {
            return;
        }

        lastUpdate = now;
        lastUpdateCount = 0;

        lightSourcesLock.readLock().lock();
        try {
            for (NeoTrackedDynamicLightSource lightSource : lightSources) {
                if (lightSource.neooptifine$updateDynamicLight(renderer)) {
                    lastUpdateCount++;
                }
            }
        } finally {
            lightSourcesLock.readLock().unlock();
        }
    }

    public int getLastUpdateCount() {
        return lastUpdateCount;
    }

    public void onWorldChanged() {
        clearLightSources();
    }

    public void updateTracking(NeoTrackedDynamicLightSource lightSource) {
        boolean enabled = lightSource.neooptifine$isDynamicLightEnabled();
        boolean shouldEnable = mode() != DynamicLightsMode.OFF
            && lightSource.neooptifine$getDynamicLightLevel().isClientSide()
            && lightSource.neooptifine$getLuminance() > 0;

        if (!enabled && shouldEnable) {
            lightSource.neooptifine$setDynamicLightEnabled(true);
        } else if (enabled && !shouldEnable) {
            lightSource.neooptifine$setDynamicLightEnabled(false);
        }
    }

    public boolean containsLightSource(NeoTrackedDynamicLightSource lightSource) {
        lightSourcesLock.readLock().lock();
        try {
            return lightSources.contains(lightSource);
        } finally {
            lightSourcesLock.readLock().unlock();
        }
    }

    public void addLightSource(NeoTrackedDynamicLightSource lightSource) {
        lightSourcesLock.writeLock().lock();
        try {
            lightSources.add(lightSource);
        } finally {
            lightSourcesLock.writeLock().unlock();
        }
    }

    public void removeLightSource(NeoTrackedDynamicLightSource lightSource) {
        lightSourcesLock.writeLock().lock();
        try {
            if (lightSources.remove(lightSource)) {
                LevelRenderer renderer = Minecraft.getInstance().levelRenderer;
                lightSource.neooptifine$resetDynamicLight();
                lightSource.neooptifine$scheduleTrackedSectionsRebuild(renderer);
                lightSource.neooptifine$clearTrackedSections();
            }
        } finally {
            lightSourcesLock.writeLock().unlock();
        }
    }

    public void clearLightSources() {
        lightSourcesLock.writeLock().lock();
        try {
            LevelRenderer renderer = Minecraft.getInstance().levelRenderer;
            for (NeoTrackedDynamicLightSource lightSource : lightSources) {
                lightSource.neooptifine$resetDynamicLight();
                lightSource.neooptifine$scheduleTrackedSectionsRebuild(renderer);
                lightSource.neooptifine$clearTrackedSections();
            }
            lightSources.clear();
        } finally {
            lightSourcesLock.writeLock().unlock();
        }
    }

    public int applyBlockLight(BlockPos pos, int packedLight) {
        return getLightmapWithDynamicLight(getDynamicLightLevel(pos), packedLight);
    }

    public int applyEntityLight(Entity entity, float partialTick, int packedLight) {
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) + (entity.getBbHeight() * 0.5D);
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        int posLight = sampleDynamicLight(x, y, z);
        int sourceLight = entity instanceof NeoTrackedDynamicLightSource source ? source.neooptifine$getLuminance() : 0;
        return getLightmapWithDynamicLight(Math.max(posLight, sourceLight), packedLight);
    }

    public double getDynamicLightLevel(BlockPos pos) {
        return sampleDynamicLightLevel(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
    }

    public int getLightmapWithDynamicLight(double dynamicLightLevel, int lightmap) {
        if (dynamicLightLevel <= 0.0D) {
            return lightmap;
        }

        int vanillaBlock = LightTexture.block(lightmap);
        if (dynamicLightLevel > vanillaBlock) {
            int luminance = (int) (dynamicLightLevel * 16.0D);
            lightmap &= 0xFFF00000;
            lightmap |= luminance & 0x000FFFFF;
        }

        return lightmap;
    }

    public static long getFastUpdateDelayMs() {
        return FAST_UPDATE_DELAY_MS;
    }

    public static LongOpenHashSet collectAffectedSections(double x, double y, double z) {
        LongOpenHashSet sections = new LongOpenHashSet();
        BlockPos.MutableBlockPos sectionPos = new BlockPos.MutableBlockPos(
            SectionPos.blockToSectionCoord(x),
            SectionPos.blockToSectionCoord(y),
            SectionPos.blockToSectionCoord(z)
        );
        sections.add(SectionPos.asLong(sectionPos.getX(), sectionPos.getY(), sectionPos.getZ()));

        Direction directionX = (Mth.floor(x) & 15) >= 8 ? Direction.EAST : Direction.WEST;
        Direction directionY = (Mth.floor(y) & 15) >= 8 ? Direction.UP : Direction.DOWN;
        Direction directionZ = (Mth.floor(z) & 15) >= 8 ? Direction.SOUTH : Direction.NORTH;

        for (int i = 0; i < 7; i++) {
            if (i % 4 == 0) {
                sectionPos.move(directionX);
            } else if (i % 4 == 1) {
                sectionPos.move(directionZ);
            } else if (i % 4 == 2) {
                sectionPos.move(directionX.getOpposite());
            } else {
                sectionPos.move(directionZ.getOpposite());
                sectionPos.move(directionY);
            }

            sections.add(SectionPos.asLong(sectionPos.getX(), sectionPos.getY(), sectionPos.getZ()));
        }

        return sections;
    }

    public static void scheduleTrackedSections(LevelRenderer renderer, LongOpenHashSet sections) {
        if (!(renderer instanceof LevelRendererAccessor accessor) || sections == null || sections.isEmpty()) {
            return;
        }

        for (long packedSection : sections) {
            accessor.neooptifine$setSectionDirty(
                SectionPos.x(packedSection),
                SectionPos.y(packedSection),
                SectionPos.z(packedSection),
                false
            );
        }
    }

    public static int resolveEntityLuminance(Entity entity) {
        int luminance = resolveSpecialEntityLuminance(entity);
        if (entity instanceof LivingEntity livingEntity) {
            luminance = Math.max(luminance, resolveLivingEntityLuminance(livingEntity));
        }
        if (entity instanceof Player player && player.isSpectator()) {
            return 0;
        }
        return luminance;
    }

    private int sampleDynamicLight(double x, double y, double z) {
        return (int) Math.round(sampleDynamicLightLevel(x, y, z));
    }

    private double sampleDynamicLightLevel(double x, double y, double z) {
        double result = 0.0D;
        lightSourcesLock.readLock().lock();
        try {
            for (NeoTrackedDynamicLightSource lightSource : lightSources) {
                int luminance = lightSource.neooptifine$getLuminance();
                if (luminance <= 0) {
                    continue;
                }

                double dx = x - lightSource.neooptifine$getDynamicLightX();
                double dy = y - lightSource.neooptifine$getDynamicLightY();
                double dz = z - lightSource.neooptifine$getDynamicLightZ();
                double distanceSquared = (dx * dx) + (dy * dy) + (dz * dz);
                if (distanceSquared > MAX_RADIUS_SQUARED) {
                    continue;
                }

                double multiplier = 1.0D - (Math.sqrt(distanceSquared) / MAX_RADIUS);
                double lightLevel = multiplier * luminance;
                if (lightLevel > result) {
                    result = lightLevel;
                }
            }
        } finally {
            lightSourcesLock.readLock().unlock();
        }

        return Mth.clamp(result, 0.0D, 15.0D);
    }

    private static int resolveSpecialEntityLuminance(Entity entity) {
        if (entity.isOnFire()) {
            return TORCH_LIGHT_LEVEL;
        }
        if (entity instanceof Blaze || entity instanceof AbstractHurtingProjectile || entity instanceof PrimedTnt) {
            return TORCH_LIGHT_LEVEL;
        }
        if (entity instanceof Creeper creeper && creeper.getSwelling(0.0F) > 0.001F) {
            return TORCH_LIGHT_LEVEL;
        }
        if (entity instanceof MagmaCube magmaCube) {
            return magmaCube.getSize() > 0 ? TORCH_LIGHT_LEVEL : 0;
        }
        if (entity instanceof GlowSquid) {
            return TORCH_LIGHT_LEVEL;
        }
        if (entity instanceof GlowItemFrame) {
            return TORCH_LIGHT_LEVEL;
        }
        if (entity instanceof ExperienceOrb) {
            return TORCH_LIGHT_LEVEL;
        }
        if (entity instanceof ItemEntity itemEntity) {
            return resolveDroppedItemLuminance(itemEntity.getItem());
        }
        return 0;
    }

    private static int resolveLivingEntityLuminance(LivingEntity entity) {
        return Math.max(
            resolveItemLuminance(entity.getMainHandItem()),
            resolveItemLuminance(entity.getOffhandItem())
        );
    }

    private static int resolveItemLuminance(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            BlockState blockState = blockItem.getBlock().defaultBlockState();
            return blockState.getLightEmission() > 0 ? TORCH_LIGHT_LEVEL : 0;
        }
        if (stack.is(Items.LAVA_BUCKET)) {
            return TORCH_LIGHT_LEVEL;
        }
        if (stack.is(Items.BLAZE_ROD) || stack.is(Items.BLAZE_POWDER)) {
            return TORCH_LIGHT_LEVEL;
        }
        if (stack.is(Items.GLOWSTONE_DUST) || stack.is(Items.PRISMARINE_CRYSTALS) || stack.is(Items.GLOW_INK_SAC)) {
            return TORCH_LIGHT_LEVEL;
        }
        if (stack.is(Items.MAGMA_CREAM)) {
            return TORCH_LIGHT_LEVEL;
        }
        if (stack.is(Items.NETHER_STAR)) {
            return TORCH_LIGHT_LEVEL;
        }
        return 0;
    }

    private static int resolveDroppedItemLuminance(ItemStack stack) {
        return resolveItemLuminance(stack) > 0 ? REDSTONE_TORCH_LIGHT_LEVEL : 0;
    }
}
