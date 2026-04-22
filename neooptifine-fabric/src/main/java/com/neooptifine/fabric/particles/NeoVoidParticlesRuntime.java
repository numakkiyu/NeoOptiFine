package com.neooptifine.fabric.particles;

import com.neooptifine.fabric.NeoOptiFineClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public final class NeoVoidParticlesRuntime {
    private static final int SAMPLE_RADIUS = 16;
    private static final int FULL_ATTEMPTS_PER_TICK = 1000;
    private static final int MAX_RELATIVE_SPAWN_Y = 7;
    private static final double MOTION_SCALE = 0.0025D;

    public void tickClient(Minecraft client) {
        if (client == null || client.isPaused() || client.level == null || client.player == null) {
            return;
        }
        if (!NeoOptiFineClientState.config().voidParticlesEnabled()) {
            return;
        }

        ClientLevel level = client.level;
        if (!supportsVoidParticles(level)) {
            return;
        }

        int baseX = Mth.floor(client.player.getX());
        int baseY = Mth.floor(client.player.getY());
        int baseZ = Mth.floor(client.player.getZ());
        if (baseY - level.getMinBuildHeight() > MAX_RELATIVE_SPAWN_Y + SAMPLE_RADIUS - 1) {
            return;
        }

        int attempts = getAttemptCount(client.options.particles().get());
        if (attempts <= 0) {
            return;
        }

        RandomSource random = level.random;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < attempts; attempt++) {
            int x = baseX + random.nextInt(SAMPLE_RADIUS) - random.nextInt(SAMPLE_RADIUS);
            int y = baseY + random.nextInt(SAMPLE_RADIUS) - random.nextInt(SAMPLE_RADIUS);
            int z = baseZ + random.nextInt(SAMPLE_RADIUS) - random.nextInt(SAMPLE_RADIUS);
            cursor.set(x, y, z);
            if (!level.isInWorldBounds(cursor) || !level.isLoaded(cursor) || !level.isEmptyBlock(cursor)) {
                continue;
            }

            int relativeY = y - level.getMinBuildHeight();
            if (relativeY < 0 || random.nextInt(8) <= relativeY) {
                continue;
            }

            client.particleEngine.add(
                new NeoVoidParticle(
                    level,
                    x + random.nextDouble(),
                    y + random.nextDouble(),
                    z + random.nextDouble(),
                    (random.nextDouble() - 0.5D) * MOTION_SCALE,
                    (random.nextDouble() - 0.5D) * MOTION_SCALE,
                    (random.nextDouble() - 0.5D) * MOTION_SCALE
                )
            );
        }
    }

    static boolean supportsVoidParticles(ClientLevel level) {
        if (level == null) {
            return false;
        }
        if (level.dimension() != Level.OVERWORLD || !level.dimensionType().hasSkyLight()) {
            return false;
        }

        return level.getLevelData().getHorizonHeight(level) > level.getMinBuildHeight();
    }

    static int getAttemptCount(ParticleStatus particleStatus) {
        if (particleStatus == null) {
            return FULL_ATTEMPTS_PER_TICK;
        }

        return switch (particleStatus) {
            case ALL -> FULL_ATTEMPTS_PER_TICK;
            case DECREASED -> FULL_ATTEMPTS_PER_TICK / 2;
            case MINIMAL -> FULL_ATTEMPTS_PER_TICK / 4;
        };
    }
}
