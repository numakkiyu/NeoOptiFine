package com.neooptifine.fabric.cape;

import com.mojang.blaze3d.platform.NativeImage;
import com.neooptifine.cape.CapeService;
import com.neooptifine.cape.CapeState;
import com.neooptifine.util.NeoOptiFineExecutors;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class OptiFineCapeManager implements CapeService {
    private static final System.Logger LOGGER = System.getLogger("neooptifine");
    private static final String CAPE_ENDPOINT = "http://s.optifine.net/capes/";
    private static final long RETRY_DELAY_MS = 300_000L;
    private static final ResourceLocation DEFAULT_ELYTRA_TEXTURE = new ResourceLocation("textures/entity/elytra.png");

    private final Map<String, CapeEntry> capes = new ConcurrentHashMap<>();

    @Override
    public CapeState getCapeState(String playerName) {
        CapeEntry entry = capes.get(normalize(playerName));
        return entry == null ? CapeState.UNREQUESTED : entry.state();
    }

    public ResourceLocation getCapeTexture(AbstractClientPlayer player) {
        CapeEntry existing = getOrRequestEntry(player);
        if (existing == null) {
            return null;
        }

        return existing.capeTexture();
    }

    public ResourceLocation getElytraTexture(AbstractClientPlayer player) {
        CapeEntry existing = getOrRequestEntry(player);
        if (existing == null) {
            return DEFAULT_ELYTRA_TEXTURE;
        }
        if (existing.state() == CapeState.MISSING && existing.canRetry()) {
            return DEFAULT_ELYTRA_TEXTURE;
        }

        ResourceLocation elytraTexture = existing.elytraTexture();
        return elytraTexture == null ? DEFAULT_ELYTRA_TEXTURE : elytraTexture;
    }

    public void reloadAll() {
        capes.clear();
    }

    private CapeEntry requestCape(String playerName) {
        CapeEntry entry = new CapeEntry(CapeState.LOADING, null, null, System.currentTimeMillis());
        NeoOptiFineExecutors.ioExecutor().submit(() -> loadCape(playerName));
        return entry;
    }

    private void loadCape(String playerName) {
        String key = normalize(playerName);
        HttpURLConnection connection = null;

        try {
            connection = (HttpURLConnection) new URL(CAPE_ENDPOINT + playerName + ".png").openConnection();
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.setInstanceFollowRedirects(true);

            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                capes.put(key, new CapeEntry(CapeState.MISSING, null, null, System.currentTimeMillis()));
                return;
            }

            try (InputStream inputStream = connection.getInputStream()) {
                NativeImage source = NativeImage.read(inputStream);
                NativeImage normalized = normalizeCape(source);
                boolean hasEmbeddedElytra = hasEmbeddedElytra(source);
                source.close();

                Minecraft.getInstance().execute(() -> {
                    ResourceLocation texture = Minecraft.getInstance()
                        .getTextureManager()
                        .register("neooptifine/capes/" + key, new DynamicTexture(normalized));
                    capes.put(key, new CapeEntry(
                        CapeState.AVAILABLE,
                        texture,
                        hasEmbeddedElytra ? texture : DEFAULT_ELYTRA_TEXTURE,
                        System.currentTimeMillis()
                    ));
                });
            }
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.DEBUG, "Unable to load OptiFine cape for " + playerName, exception);
            capes.put(key, new CapeEntry(CapeState.MISSING, null, null, System.currentTimeMillis()));
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static NativeImage normalizeCape(NativeImage source) {
        int ratio = Math.max(1, source.getWidth() / 46);
        int width = 64 * ratio;
        int height = 32 * ratio;
        NativeImage normalized = new NativeImage(width, height, true);
        int copyWidth = Math.min(source.getWidth(), width);
        int copyHeight = Math.min(source.getHeight(), height);
        for (int y = 0; y < copyHeight; y++) {
            for (int x = 0; x < copyWidth; x++) {
                normalized.setPixelRGBA(x, y, source.getPixelRGBA(x, y));
            }
        }
        return normalized;
    }

    private static boolean hasEmbeddedElytra(NativeImage source) {
        if (source.getWidth() % 46 != 0 || source.getHeight() != (source.getWidth() / 46) * 22) {
            return false;
        }

        int ratio = source.getWidth() / 46;
        int startX = 22 * ratio;
        int endX = 46 * ratio;
        int endY = 22 * ratio;
        int excludeX0 = 24 * ratio;
        int excludeX1 = 44 * ratio;
        int excludeY = 2 * ratio;
        int background = source.getPixelRGBA(source.getWidth() - 1, source.getHeight() - 1);

        for (int x = startX; x < endX; x++) {
            for (int y = 0; y < endY; y++) {
                if (y < excludeY && (x < excludeX0 || x >= excludeX1)) {
                    continue;
                }
                if (source.getPixelRGBA(x, y) != background) {
                    return true;
                }
            }
        }

        return false;
    }

    private static String normalize(String playerName) {
        return playerName.toLowerCase(java.util.Locale.ROOT);
    }

    private CapeEntry getOrRequestEntry(AbstractClientPlayer player) {
        String playerName = player.getGameProfile().getName();
        if (playerName == null || playerName.isBlank()) {
            return null;
        }

        String key = normalize(playerName);
        CapeEntry existing = capes.computeIfAbsent(key, ignored -> requestCape(playerName));
        if (existing.state() == CapeState.MISSING && existing.canRetry()) {
            capes.put(key, requestCape(playerName));
            existing = capes.get(key);
        }
        return existing;
    }

    private record CapeEntry(CapeState state, ResourceLocation capeTexture, ResourceLocation elytraTexture, long updatedAt) {
        boolean canRetry() {
            return state == CapeState.MISSING && (System.currentTimeMillis() - updatedAt) >= RETRY_DELAY_MS;
        }
    }
}
