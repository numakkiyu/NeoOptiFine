package com.neooptifine.quality;

public enum QualityFeatureId {
    ANTIALIASING("antialiasing"),
    EMISSIVE_TEXTURES("emissive_textures"),
    RANDOM_ENTITIES("random_entities"),
    BETTER_GRASS("better_grass"),
    BETTER_SNOW("better_snow"),
    CUSTOM_FONTS("custom_fonts"),
    CUSTOM_COLORS("custom_colors"),
    CONNECTED_TEXTURES("connected_textures"),
    NATURAL_TEXTURES("natural_textures"),
    CUSTOM_SKY("custom_sky"),
    CUSTOM_ITEMS("custom_items"),
    CUSTOM_ENTITY_MODELS("custom_entity_models"),
    CUSTOM_GUI("custom_gui");

    private final String optionId;

    QualityFeatureId(String optionId) {
        this.optionId = optionId;
    }

    public String optionId() {
        return optionId;
    }
}
