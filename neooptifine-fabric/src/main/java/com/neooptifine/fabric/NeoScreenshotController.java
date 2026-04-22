package com.neooptifine.fabric;

import com.neooptifine.config.ScreenshotSize;
import java.io.File;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class NeoScreenshotController {
    private static final System.Logger LOGGER = System.getLogger("neooptifine");

    private NeoScreenshotController() {
    }

    public static void captureScaledScreenshot(Minecraft minecraft, ScreenshotSize screenshotSize) {
        if (minecraft == null || screenshotSize == null) {
            return;
        }

        int scale = Math.max(1, screenshotSize.scale());
        if (scale <= 1) {
            return;
        }

        int width = minecraft.getWindow().getWidth();
        int height = minecraft.getWindow().getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        Component result = invokeHugeScreenshot(
            minecraft,
            minecraft.gameDirectory,
            width,
            height,
            width * scale,
            height * scale
        );
        if (result == null) {
            return;
        }

        minecraft.execute(() -> minecraft.gui.getChat().addMessage(result));
    }

    private static Component invokeHugeScreenshot(
        Minecraft minecraft,
        File gameDirectory,
        int tileWidth,
        int tileHeight,
        int width,
        int height
    ) {
        try {
            Method method = Minecraft.class.getDeclaredMethod(
                "grabHugeScreenshot",
                File.class,
                int.class,
                int.class,
                int.class,
                int.class
            );
            method.setAccessible(true);
            return (Component) method.invoke(minecraft, gameDirectory, tileWidth, tileHeight, width, height);
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to capture scaled screenshot via Minecraft.grabHugeScreenshot.", exception);
            return null;
        }
    }
}
