package com.neooptifine.fabric.compat;

import com.neooptifine.fabric.mixin.client.KeyMappingAccessor;
import com.neooptifine.i18n.NeoOptiFineLanguageKeys;
import com.neooptifine.mapping.BackendAvailability;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;

public final class IrisCompat {
    private static final String MOD_ID = "iris";
    private static final String API_CLASS_NAME = "net.irisshaders.iris.api.v0.IrisApi";
    private static final String ROOT_CLASS_NAME = "net.irisshaders.iris.Iris";
    private static final String IRIS_KEY_CATEGORY = "iris.keybinds";
    private static final String IRIS_KEY_PREFIX = "iris.keybind.";
    private static final System.Logger LOGGER = System.getLogger("neooptifine");
    private static boolean keyBindingCategoryUnified;

    private IrisCompat() {
    }

    public static boolean isAvailable() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID) && hasClass(API_CLASS_NAME) && hasClass(ROOT_CLASS_NAME);
    }

    public static BackendAvailability availability() {
        return isAvailable() ? BackendAvailability.AVAILABLE : BackendAvailability.UNAVAILABLE;
    }

    public static boolean areShadersEnabled() {
        if (!isAvailable()) {
            return false;
        }

        try {
            Object apiConfig = getApiConfig();
            if (apiConfig == null) {
                return false;
            }

            Method method = apiConfig.getClass().getMethod("areShadersEnabled");
            return Boolean.TRUE.equals(method.invoke(apiConfig)) && hasSelectedShaderPack(getRuntimeConfig());
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read Iris shader state.", exception);
            return false;
        }
    }

    public static void setShadersEnabled(boolean enabled) {
        if (!isAvailable()) {
            return;
        }

        try {
            Object apiConfig = getApiConfig();
            if (apiConfig == null) {
                return;
            }

            ensureShaderCompatibleGraphicsMode(enabled);
            Method method = apiConfig.getClass().getMethod("setShadersEnabledAndApply", boolean.class);
            method.invoke(apiConfig, enabled && hasSelectedShaderPack(getRuntimeConfig()));
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to update Iris shader state.", exception);
        }
    }

    public static void ensureStableDefaults() {
        if (!isAvailable()) {
            return;
        }

        try {
            Path configPath = FabricLoader.getInstance().getGameDir().resolve("config").resolve("iris.properties");
            if (!Files.isRegularFile(configPath)) {
                return;
            }

            Properties properties = new Properties();
            try (InputStream inputStream = Files.newInputStream(configPath)) {
                properties.load(inputStream);
            }

            String shaderPack = properties.getProperty("shaderPack", "").trim();
            boolean enabled = Boolean.parseBoolean(properties.getProperty("enableShaders", "false"));
            ensureShaderCompatibleGraphicsMode(enabled && !shaderPack.isEmpty());
            if (!enabled || !shaderPack.isEmpty()) {
                return;
            }

            properties.setProperty("enableShaders", "false");
            try (OutputStream outputStream = Files.newOutputStream(configPath)) {
                properties.store(outputStream, "NeoOptiFine sanitized invalid Iris default state");
            }
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to sanitize Iris shader defaults.", exception);
        }
    }

    public static void unifyKeyBindingCategory() {
        keyBindingCategoryUnified = false;
    }

    public static void syncUnifiedKeyBindingCategory(Minecraft minecraft) {
        if (keyBindingCategoryUnified || !isAvailable() || minecraft == null || minecraft.options == null) {
            return;
        }

        int updatedCount = 0;
        for (KeyMapping keyMapping : minecraft.options.keyMappings) {
            if (!(keyMapping instanceof KeyMappingAccessor accessor)) {
                continue;
            }

            String category = accessor.neooptifine$getCategory();
            if (!IRIS_KEY_CATEGORY.equals(category) && !keyMapping.getName().startsWith(IRIS_KEY_PREFIX)) {
                continue;
            }

            accessor.neooptifine$setCategory(NeoOptiFineLanguageKeys.KEY_CATEGORY);
            updatedCount++;
        }

        if (updatedCount <= 0) {
            return;
        }

        keyBindingCategoryUnified = true;
        LOGGER.log(System.Logger.Level.INFO, "Unified {0} Iris key bindings into NeoOptiFine category.", updatedCount);
    }

    public static void unifyKeyBindingCategoryLegacy() {
        if (!isAvailable()) {
            return;
        }

        try {
            Class<?> irisClass = Class.forName(ROOT_CLASS_NAME);
            for (String fieldName : List.of(
                "reloadKeybind",
                "toggleShadersKeybind",
                "shaderpackScreenKeybind",
                "wireframeKeybind"
            )) {
                Field field = irisClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(null);
                if (value instanceof KeyMapping keyMapping) {
                    ((KeyMappingAccessor) keyMapping).neooptifine$setCategory(NeoOptiFineLanguageKeys.KEY_CATEGORY);
                }
            }
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to unify Iris key binding categories.", exception);
        }
    }

    public static void openMainScreen(Minecraft minecraft, Screen parent) {
        if (!isAvailable()) {
            return;
        }

        try {
            Object api = getApi();
            Method method = api.getClass().getMethod("openMainIrisScreenObj", Object.class);
            Object screen = method.invoke(api, parent);
            if (screen instanceof Screen targetScreen) {
                minecraft.setScreen(targetScreen);
            }
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to open Iris main screen.", exception);
        }
    }

    public static void openCurrentShaderPackOptions(Minecraft minecraft, Screen parent) {
        if (!isAvailable()) {
            return;
        }

        try {
            Class<?> screenClass = Class.forName("net.irisshaders.iris.gui.screen.ShaderPackScreen");
            Object screen = screenClass.getConstructor(Screen.class).newInstance(parent);
            if (!(screen instanceof Screen targetScreen)) {
                return;
            }

            Method bottomRowOption = screenClass.getMethod("getBottomRowOption");
            minecraft.setScreen(targetScreen);
            minecraft.execute(() -> pressBottomRowOption(targetScreen, bottomRowOption));
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to open Iris shader option screen.", exception);
        }
    }

    public static List<String> listShaderPacks() {
        if (!isAvailable()) {
            return List.of();
        }

        try {
            Path shaderPackDirectory = shaderPackDirectory();
            Files.createDirectories(shaderPackDirectory);

            Method validator = Class.forName(ROOT_CLASS_NAME).getMethod("isValidToShowPack", Path.class);
            List<String> shaderPacks = new ArrayList<>();
            try (Stream<Path> stream = Files.list(shaderPackDirectory)) {
                stream
                    .filter(path -> isVisibleShaderPack(path, validator))
                    .map(path -> path.getFileName().toString())
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(shaderPacks::add);
            }
            return List.copyOf(shaderPacks);
        } catch (ReflectiveOperationException | IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to enumerate Iris shader packs.", exception);
            return List.of();
        }
    }

    public static String selectedShaderPackName() {
        if (!isAvailable()) {
            return "";
        }

        try {
            Object runtimeConfig = getRuntimeConfig();
            Method method = runtimeConfig.getClass().getMethod("getShaderPackName");
            Object rawValue = method.invoke(runtimeConfig);
            if (rawValue instanceof Optional<?> optional) {
                return optional
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .orElse("");
            }
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read the selected Iris shader pack.", exception);
        }

        return "";
    }

    public static Path shaderPackDirectory() throws ReflectiveOperationException {
        Class<?> irisClass = Class.forName(ROOT_CLASS_NAME);
        Method method = irisClass.getMethod("getShaderpacksDirectory");
        return (Path) method.invoke(null);
    }

    public static boolean applyShaderPackSelection(String shaderPackName) {
        if (!isAvailable()) {
            return false;
        }

        String normalizedName = shaderPackName == null ? "" : shaderPackName.trim();
        boolean enabled = !normalizedName.isEmpty();

        try {
            Object runtimeConfig = getRuntimeConfig();
            Method setShaderPackName = runtimeConfig.getClass().getMethod("setShaderPackName", String.class);
            Method setShadersEnabled = runtimeConfig.getClass().getMethod("setShadersEnabled", boolean.class);
            Method save = runtimeConfig.getClass().getMethod("save");

            ensureShaderCompatibleGraphicsMode(enabled);
            setShaderPackName.invoke(runtimeConfig, normalizedName);
            setShadersEnabled.invoke(runtimeConfig, enabled);
            save.invoke(runtimeConfig);

            Object apiConfig = getApiConfig();
            Method setEnabledAndApply = apiConfig.getClass().getMethod("setShadersEnabledAndApply", boolean.class);
            setEnabledAndApply.invoke(apiConfig, enabled);
            return true;
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to apply Iris shader pack selection.", exception);
            return false;
        }
    }

    public static void ensureCurrentShaderCompatibleGraphicsMode() {
        ensureShaderCompatibleGraphicsMode(areShadersEnabled());
    }

    private static Object getApiConfig() throws ReflectiveOperationException {
        Object api = getApi();
        Method method = api.getClass().getMethod("getConfig");
        return method.invoke(api);
    }

    private static Object getRuntimeConfig() throws ReflectiveOperationException {
        Class<?> irisClass = Class.forName(ROOT_CLASS_NAME);
        Method method = irisClass.getMethod("getIrisConfig");
        return method.invoke(null);
    }

    private static Object getApi() throws ReflectiveOperationException {
        Class<?> irisApiClass = Class.forName(API_CLASS_NAME);
        Method getInstance = irisApiClass.getMethod("getInstance");
        return getInstance.invoke(null);
    }

    private static boolean hasSelectedShaderPack(Object config) throws ReflectiveOperationException {
        if (config == null) {
            return false;
        }

        Method getShaderPackName = config.getClass().getMethod("getShaderPackName");
        Object rawValue = getShaderPackName.invoke(config);
        if (!(rawValue instanceof Optional<?> optional)) {
            return false;
        }

        return optional
            .map(Object::toString)
            .map(String::trim)
            .filter(value -> !value.isEmpty())
            .isPresent();
    }

    private static boolean isVisibleShaderPack(Path path, Method validator) {
        try {
            return Boolean.TRUE.equals(validator.invoke(null, path));
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to validate an Iris shader pack entry.", exception);
            return false;
        }
    }

    private static void pressBottomRowOption(Screen targetScreen, Method bottomRowOption) {
        try {
            Object button = bottomRowOption.invoke(targetScreen);
            if (button instanceof Button actionButton && actionButton.active) {
                actionButton.onPress();
            }
        } catch (ReflectiveOperationException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to open the current Iris shader option menu.", exception);
        }
    }

    private static void ensureShaderCompatibleGraphicsMode(boolean enablingShaders) {
        if (!enablingShaders) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return;
        }

        if (minecraft.options.graphicsMode().get() != GraphicsStatus.FABULOUS) {
            return;
        }

        minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
        minecraft.options.save();
        if (minecraft.levelRenderer != null) {
            minecraft.levelRenderer.allChanged();
        }
    }

    private static boolean hasClass(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }
}
