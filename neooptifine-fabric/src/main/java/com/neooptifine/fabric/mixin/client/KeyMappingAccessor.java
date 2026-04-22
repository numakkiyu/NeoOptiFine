package com.neooptifine.fabric.mixin.client;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    @Accessor("category")
    String neooptifine$getCategory();

    @Mutable
    @Accessor("category")
    void neooptifine$setCategory(String value);
}
