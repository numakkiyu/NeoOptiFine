package com.neooptifine.fabric.mixin.client;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftServer.class)
public interface MinecraftServerAutosaveAccessor {
    @Accessor("ticksUntilAutosave")
    void neooptifine$setTicksUntilAutosave(int ticksUntilAutosave);
}
