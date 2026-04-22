package com.neooptifine.fabric.quality;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.neooptifine.fabric.NeoOptiFineClientState;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public final class NeoNaturalTextures implements IdentifiableResourceReloadListener, SimpleSynchronousResourceReloadListener {
    private static final System.Logger LOGGER = System.getLogger("neooptifine");
    private static final ResourceLocation RELOAD_ID = new ResourceLocation("neooptifine", "natural_textures");
    private static final int STRIDE = DefaultVertexFormat.BLOCK.getVertexSize();
    private static final int UV0 = 4;

    private final Map<BakedQuad, BakedQuad[]> transformedQuadCache = new WeakHashMap<>();
    private volatile Map<ResourceLocation, NaturalTextureRule> rules = Map.of();

    @Override
    public ResourceLocation getFabricId() {
        return RELOAD_ID;
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        this.rules = loadRules(manager);
        synchronized (transformedQuadCache) {
            transformedQuadCache.clear();
        }
    }

    public List<BakedQuad> transform(List<BakedQuad> quads, BlockState state, RandomSource random) {
        if (state == null || quads.isEmpty() || !NeoOptiFineClientState.config().naturalTexturesEnabled()) {
            return quads;
        }

        Map<ResourceLocation, NaturalTextureRule> activeRules = this.rules;
        if (activeRules.isEmpty()) {
            return quads;
        }

        int selector = random.nextInt();
        boolean changed = false;
        List<BakedQuad> transformed = new ArrayList<>(quads.size());
        for (int index = 0; index < quads.size(); index++) {
            BakedQuad quad = quads.get(index);
            BakedQuad transformedQuad = transformQuad(quad, activeRules, selector, index);
            changed |= transformedQuad != quad;
            transformed.add(transformedQuad);
        }

        return changed ? List.copyOf(transformed) : quads;
    }

    private BakedQuad transformQuad(
        BakedQuad quad,
        Map<ResourceLocation, NaturalTextureRule> activeRules,
        int selector,
        int quadIndex
    ) {
        TextureAtlasSprite sprite = quad.getSprite();
        if (sprite == null || sprite.contents() == null) {
            return quad;
        }

        NaturalTextureRule rule = activeRules.get(sprite.contents().name());
        if (rule == null) {
            return quad;
        }

        int hash = selector ^ quadIndex ^ sprite.contents().name().hashCode();
        int rotation = rule.resolveRotation(hash);
        boolean flip = rule.allowFlip() && ((hash >>> 3) & 1) != 0;
        if (rotation == 0 && !flip) {
            return quad;
        }

        int cacheIndex = rotation + (flip ? 4 : 0);
        synchronized (transformedQuadCache) {
            BakedQuad[] variants = transformedQuadCache.computeIfAbsent(quad, ignored -> new BakedQuad[8]);
            BakedQuad cached = variants[cacheIndex];
            if (cached == null) {
                cached = createVariant(quad, rotation, flip);
                variants[cacheIndex] = cached;
            }
            return cached;
        }
    }

    private static BakedQuad createVariant(BakedQuad quad, int rotation, boolean flip) {
        int[] vertices = quad.getVertices().clone();
        TextureAtlasSprite sprite = quad.getSprite();
        float u0 = sprite.getU0();
        float v0 = sprite.getV0();
        float uSpan = sprite.getU1() - u0;
        float vSpan = sprite.getV1() - v0;
        if (uSpan == 0.0F || vSpan == 0.0F) {
            return quad;
        }

        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * STRIDE + UV0;
            float u = (Float.intBitsToFloat(vertices[offset]) - u0) / uSpan;
            float v = (Float.intBitsToFloat(vertices[offset + 1]) - v0) / vSpan;

            if (flip) {
                u = 1.0F - u;
            }

            float rotatedU;
            float rotatedV;
            switch (rotation) {
                case 1 -> {
                    rotatedU = 1.0F - v;
                    rotatedV = u;
                }
                case 2 -> {
                    rotatedU = 1.0F - u;
                    rotatedV = 1.0F - v;
                }
                case 3 -> {
                    rotatedU = v;
                    rotatedV = 1.0F - u;
                }
                default -> {
                    rotatedU = u;
                    rotatedV = v;
                }
            }

            vertices[offset] = Float.floatToRawIntBits(u0 + rotatedU * uSpan);
            vertices[offset + 1] = Float.floatToRawIntBits(v0 + rotatedV * vSpan);
        }

        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), sprite, quad.isShade());
    }

    private static Map<ResourceLocation, NaturalTextureRule> loadRules(ResourceManager manager) {
        Map<ResourceLocation, NaturalTextureRule> loaded = new LinkedHashMap<>();
        Map<ResourceLocation, List<Resource>> resourceStacks = manager.listResourceStacks(
            "optifine",
            location -> "optifine/natural.properties".equals(location.getPath())
        );
        for (Map.Entry<ResourceLocation, List<Resource>> entry : resourceStacks.entrySet()) {
            List<Resource> stack = entry.getValue();
            for (int index = stack.size() - 1; index >= 0; index--) {
                parseRules(stack.get(index), entry.getKey().getNamespace(), loaded);
            }
        }
        return Map.copyOf(loaded);
    }

    private static void parseRules(Resource resource, String namespace, Map<ResourceLocation, NaturalTextureRule> sink) {
        try (BufferedReader reader = resource.openAsReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = stripComment(line).trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                int separator = trimmed.indexOf('=');
                if (separator <= 0 || separator == trimmed.length() - 1) {
                    continue;
                }

                ResourceLocation spriteId = normalizeSpriteId(namespace, trimmed.substring(0, separator).trim());
                NaturalTextureRule rule = NaturalTextureRule.parse(trimmed.substring(separator + 1).trim());
                if (spriteId != null && rule != null) {
                    sink.put(spriteId, rule);
                }
            }
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Unable to read natural.properties resource.", exception);
        }
    }

    private static String stripComment(String line) {
        int commentIndex = line.indexOf('#');
        return commentIndex >= 0 ? line.substring(0, commentIndex) : line;
    }

    private static ResourceLocation normalizeSpriteId(String namespace, String key) {
        String resolvedNamespace = namespace;
        String resolvedPath = key.replace('\\', '/');
        int namespaceSeparator = resolvedPath.indexOf(':');
        if (namespaceSeparator >= 0) {
            resolvedNamespace = resolvedPath.substring(0, namespaceSeparator);
            resolvedPath = resolvedPath.substring(namespaceSeparator + 1);
        }

        if (resolvedPath.startsWith("textures/")) {
            resolvedPath = resolvedPath.substring("textures/".length());
        }
        if (resolvedPath.endsWith(".png")) {
            resolvedPath = resolvedPath.substring(0, resolvedPath.length() - 4);
        }
        if (!resolvedPath.contains("/")) {
            resolvedPath = "block/" + resolvedPath;
        }

        try {
            return new ResourceLocation(resolvedNamespace, resolvedPath);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private record NaturalTextureRule(int rotations, boolean allowFlip) {
        private static NaturalTextureRule parse(String value) {
            int rotations = 4;
            boolean flip = false;
            String normalized = value.trim().toUpperCase();
            if (normalized.isEmpty()) {
                return null;
            }
            if (normalized.endsWith("F")) {
                flip = true;
                normalized = normalized.substring(0, normalized.length() - 1);
            }
            if (!normalized.isEmpty()) {
                try {
                    rotations = Integer.parseInt(normalized);
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
            if (rotations != 2 && rotations != 4) {
                return null;
            }
            return new NaturalTextureRule(rotations, flip);
        }

        private int resolveRotation(int hash) {
            if (rotations == 2) {
                return (Math.floorMod(hash, 2)) * 2;
            }
            return Math.floorMod(hash, 4);
        }
    }
}
