package com.neooptifine.fabric.mixin.client;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftScreenshotAccessor {
    @Invoker("grabHugeScreenshot")
    Component neooptifine$grabHugeScreenshot(File gameDirectory, int tileWidth, int tileHeight, int width, int height);
}
