package com.neooptifine.fabric;

import com.neooptifine.fabric.ui.AboutScreen;
import com.neooptifine.fabric.ui.AnimationsScreen;
import com.neooptifine.fabric.ui.MenuScreen;
import com.neooptifine.fabric.ui.OtherScreen;
import com.neooptifine.fabric.compat.IrisCompat;
import com.neooptifine.fabric.ui.ShaderScreen;
import com.neooptifine.fabric.ui.VideoScreen;
import com.neooptifine.ui.ClassicMenuId;
import com.neooptifine.ui.ClassicUiNavigator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;

public final class FabricClassicUiNavigator implements ClassicUiNavigator {
    public static void openVideoSettings(Screen lastScreen, Options options) {
        Minecraft.getInstance().setScreen(new VideoScreen(lastScreen, options));
    }

    public static void openSubMenu(Screen lastScreen, Options options, ClassicMenuId menuId) {
        if (menuId == ClassicMenuId.SHADERS && IrisCompat.isAvailable()) {
            IrisCompat.openMainScreen(Minecraft.getInstance(), lastScreen);
            return;
        }

        Screen target = switch (menuId) {
            case ANIMATIONS -> new AnimationsScreen(lastScreen, options);
            case OTHER -> new OtherScreen(lastScreen, options);
            case SHADERS -> new ShaderScreen(lastScreen, options);
            default -> new MenuScreen(lastScreen, options, menuId);
        };
        Minecraft.getInstance().setScreen(target);
    }

    public static void openAbout(Screen lastScreen) {
        Minecraft.getInstance().setScreen(new AboutScreen(lastScreen));
    }

    @Override
    public void openVideoSettings() {
        Minecraft minecraft = Minecraft.getInstance();
        openVideoSettings(minecraft.screen, minecraft.options);
    }

    @Override
    public void openSubMenu(ClassicMenuId menuId) {
        Minecraft minecraft = Minecraft.getInstance();
        openSubMenu(minecraft.screen, minecraft.options, menuId);
    }
}
