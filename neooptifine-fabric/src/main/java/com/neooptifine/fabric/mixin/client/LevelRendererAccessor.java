package com.neooptifine.fabric.mixin.client;

import java.util.Set;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
    @Accessor("renderedEntities")
    int neooptifine$getRenderedEntities();

    @Accessor("globalBlockEntities")
    Set<BlockEntity> neooptifine$getGlobalBlockEntities();

    @Invoker("setSectionDirty")
    void neooptifine$setSectionDirty(int x, int y, int z, boolean important);
}
