package com.neooptifine.fabric.quality;

import com.neooptifine.fabric.NeoOptiFineClientState;
import com.neooptifine.fabric.quality.bridge.BetterGrassifyBridge;
import com.neooptifine.fabric.quality.bridge.CitResewnBridge;
import com.neooptifine.fabric.quality.bridge.ContinuityBridge;
import com.neooptifine.fabric.quality.bridge.NuitBridge;
import com.neooptifine.fabric.quality.bridge.NuitInteropBridge;
import com.neooptifine.fabric.quality.bridge.OptiGuiBridge;
import com.neooptifine.fabric.quality.bridge.PolytoneBridge;
import com.neooptifine.mapping.BackendAvailability;
import com.neooptifine.quality.AntialiasingMode;
import com.neooptifine.quality.BetterGrassMode;
import com.neooptifine.quality.ConnectedTexturesMode;
import com.neooptifine.quality.QualityFeatureId;
import com.neooptifine.quality.QualityFeatureState;
import com.neooptifine.quality.QualityOwner;
import com.neooptifine.quality.QualityReloadScope;
import net.minecraft.client.Minecraft;

public final class NeoQualityService {
    private static final System.Logger LOGGER = System.getLogger("neooptifine");
    private final NeoQualityReloadCoordinator reloadCoordinator = new NeoQualityReloadCoordinator();
    private final BetterGrassifyBridge betterGrassifyBridge = new BetterGrassifyBridge();
    private final CitResewnBridge citResewnBridge = new CitResewnBridge();
    private final ContinuityBridge continuityBridge = new ContinuityBridge();
    private final NuitBridge nuitBridge = new NuitBridge();
    private final NuitInteropBridge nuitInteropBridge = new NuitInteropBridge();
    private final OptiGuiBridge optiGuiBridge = new OptiGuiBridge();
    private final PolytoneBridge polytoneBridge = new PolytoneBridge();
    private volatile boolean warnedAboutAntialiasingAvailability;
    private volatile boolean connectedTexturesPackSyncPending = true;

    public void syncRoutesFromConfig() {
        if (NeoOptiFineClientState.config().customEntityModelsEnabled()) {
            NeoOptiFineClientState.config().setCustomEntityModelsEnabled(false);
            NeoOptiFineClientState.saveConfig();
        }
        applyBetterGrass(NeoOptiFineClientState.config().betterGrassMode(), false);
        applyBetterSnow(NeoOptiFineClientState.config().betterSnowEnabled(), false);
        applyEmissiveTextures(NeoOptiFineClientState.config().emissiveTexturesEnabled(), false);
        applyConnectedTextures(NeoOptiFineClientState.config().connectedTexturesMode(), false);
        connectedTexturesPackSyncPending = false;
        applyCustomSky(NeoOptiFineClientState.config().customSkyEnabled(), false);
        applyCustomItems(NeoOptiFineClientState.config().customItemsEnabled(), false);
    }

    public void sync(Minecraft minecraft) {
        if (connectedTexturesPackSyncPending) {
            connectedTexturesPackSyncPending = false;
            if (continuityBridge.syncBuiltinResourcePacks(
                minecraft,
                connectedTexturesMode() != ConnectedTexturesMode.OFF
            )) {
                reloadCoordinator.request(QualityReloadScope.FULL);
            }
        }
        reloadCoordinator.flush(minecraft);
        logRuntimeWarnings(minecraft);
    }

    public AntialiasingMode antialiasingMode() {
        return NeoOptiFineClientState.config().antialiasingMode();
    }

    public void setAntialiasingMode(AntialiasingMode mode) {
        if (mode == null) {
            return;
        }

        NeoOptiFineClientState.config().setAntialiasingMode(mode);
        NeoOptiFineClientState.saveConfig();
    }

    public BackendAvailability antialiasingAvailability() {
        return NeoOptiFineClientState.antialiasing().availability(Minecraft.getInstance());
    }

    public boolean emissiveTexturesEnabled() {
        return NeoOptiFineClientState.config().emissiveTexturesEnabled();
    }

    public void setEmissiveTexturesEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setEmissiveTexturesEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        applyEmissiveTextures(enabled, true);
    }

    public BackendAvailability emissiveTexturesAvailability() {
        return facadeAvailability(continuityBridge.availability());
    }

    public boolean randomEntitiesEnabled() {
        return false;
    }

    public void setRandomEntitiesEnabled(boolean enabled) {
        if (NeoOptiFineClientState.config().randomEntitiesEnabled()) {
            NeoOptiFineClientState.config().setRandomEntitiesEnabled(false);
            NeoOptiFineClientState.saveConfig();
        }
    }

    public BackendAvailability randomEntitiesAvailability() {
        return BackendAvailability.UNAVAILABLE;
    }

    public BetterGrassMode betterGrassMode() {
        return NeoOptiFineClientState.config().betterGrassMode();
    }

    public void setBetterGrassMode(BetterGrassMode mode) {
        if (mode == null) {
            return;
        }

        NeoOptiFineClientState.config().setBetterGrassMode(mode);
        NeoOptiFineClientState.saveConfig();
        applyBetterGrass(mode, true);
    }

    public BackendAvailability betterGrassAvailability() {
        return facadeAvailability(betterGrassifyBridge.availability());
    }

    public boolean betterSnowEnabled() {
        return NeoOptiFineClientState.config().betterSnowEnabled();
    }

    public void setBetterSnowEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setBetterSnowEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        applyBetterSnow(enabled, true);
    }

    public BackendAvailability betterSnowAvailability() {
        return facadeAvailability(betterGrassifyBridge.availability());
    }

    public boolean customFontsEnabled() {
        return NeoOptiFineClientState.config().customFontsEnabled();
    }

    public void setCustomFontsEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setCustomFontsEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        reloadCoordinator.request(QualityReloadScope.FULL);
    }

    public BackendAvailability customFontsAvailability() {
        return BackendAvailability.AVAILABLE;
    }

    public boolean customColorsEnabled() {
        return NeoOptiFineClientState.config().customColorsEnabled();
    }

    public void setCustomColorsEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setCustomColorsEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        reloadCoordinator.request(QualityReloadScope.FULL);
    }

    public BackendAvailability customColorsAvailability() {
        return facadeAvailability(polytoneBridge.availability());
    }

    public ConnectedTexturesMode connectedTexturesMode() {
        return NeoOptiFineClientState.config().connectedTexturesMode();
    }

    public void setConnectedTexturesMode(ConnectedTexturesMode mode) {
        if (mode == null) {
            return;
        }

        NeoOptiFineClientState.config().setConnectedTexturesMode(mode);
        NeoOptiFineClientState.saveConfig();
        applyConnectedTextures(mode, true);
    }

    public BackendAvailability connectedTexturesAvailability() {
        return facadeAvailability(continuityBridge.availability());
    }

    public boolean naturalTexturesEnabled() {
        return NeoOptiFineClientState.config().naturalTexturesEnabled();
    }

    public void setNaturalTexturesEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setNaturalTexturesEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        reloadCoordinator.request(QualityReloadScope.FULL);
    }

    public BackendAvailability naturalTexturesAvailability() {
        return BackendAvailability.AVAILABLE;
    }

    public boolean customEntityModelsEnabled() {
        return false;
    }

    public void setCustomEntityModelsEnabled(boolean enabled) {
        if (NeoOptiFineClientState.config().customEntityModelsEnabled()) {
            NeoOptiFineClientState.config().setCustomEntityModelsEnabled(false);
            NeoOptiFineClientState.saveConfig();
        }
    }

    public BackendAvailability customEntityModelsAvailability() {
        return BackendAvailability.UNAVAILABLE;
    }

    public boolean customSkyEnabled() {
        return NeoOptiFineClientState.config().customSkyEnabled();
    }

    public void setCustomSkyEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setCustomSkyEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        applyCustomSky(enabled, true);
    }

    public BackendAvailability customSkyAvailability() {
        boolean nuit = nuitBridge.availability() == BackendAvailability.AVAILABLE;
        boolean interop = nuitInteropBridge.availability() == BackendAvailability.AVAILABLE;
        if (nuit && interop) {
            return BackendAvailability.AVAILABLE;
        }

        return BackendAvailability.OPTIONAL;
    }

    public boolean customItemsEnabled() {
        return NeoOptiFineClientState.config().customItemsEnabled();
    }

    public void setCustomItemsEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setCustomItemsEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        applyCustomItems(enabled, true);
    }

    public BackendAvailability customItemsAvailability() {
        return facadeAvailability(citResewnBridge.availability());
    }

    public boolean customGuiEnabled() {
        return NeoOptiFineClientState.config().customGuiEnabled();
    }

    public void setCustomGuiEnabled(boolean enabled) {
        NeoOptiFineClientState.config().setCustomGuiEnabled(enabled);
        NeoOptiFineClientState.saveConfig();
        reloadCoordinator.request(QualityReloadScope.FULL);
    }

    public BackendAvailability customGuiAvailability() {
        return facadeAvailability(optiGuiBridge.availability());
    }

    public QualityFeatureState featureState(QualityFeatureId featureId) {
        return switch (featureId) {
            case ANTIALIASING -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                antialiasingAvailability(),
                QualityReloadScope.NONE,
                antialiasingMode().enabled(),
                false,
                "Neo routes the classic antialiasing slider to a guarded post-process AA path; the configured level remains editable and only the runtime effect is suspended while Iris shaders are active."
            );
            case EMISSIVE_TEXTURES -> new QualityFeatureState(
                featureId,
                QualityOwner.CONTINUITY,
                emissiveTexturesAvailability(),
                QualityReloadScope.WORLD_RENDERER,
                emissiveTexturesEnabled(),
                false,
                "Neo routes the classic emissive textures toggle to Continuity on the current 1.20.4 line; the ETF entity-emissive carrier was removed after a confirmed Sodium conflict and negative optimization path."
            );
            case RANDOM_ENTITIES -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                randomEntitiesAvailability(),
                QualityReloadScope.ENTITY,
                false,
                true,
                "Random entities is intentionally unavailable on the current 1.20.4 Neo mainline because the ETF carrier was removed after a confirmed Sodium conflict and negative optimization path."
            );
            case BETTER_GRASS -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                betterGrassAvailability(),
                QualityReloadScope.FULL,
                betterGrassMode() != BetterGrassMode.OFF,
                true,
                "Neo stores the classic better grass mode and forwards it to BetterGrassify when that optional carrier is present."
            );
            case BETTER_SNOW -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                betterSnowAvailability(),
                QualityReloadScope.FULL,
                betterSnowEnabled(),
                true,
                "Neo stores the classic better snow toggle and forwards it to BetterGrassify when available."
            );
            case CUSTOM_FONTS -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                customFontsAvailability(),
                QualityReloadScope.FULL,
                customFontsEnabled(),
                true,
                "Custom fonts is gated by Neo at the client resource-manager layer so font JSON and font textures from external packs can be disabled without disabling the pack itself."
            );
            case CUSTOM_COLORS -> new QualityFeatureState(
                featureId,
                QualityOwner.POLYTONE,
                customColorsAvailability(),
                QualityReloadScope.FULL,
                customColorsEnabled(),
                true,
                "Custom colors is carried by Polytone behind a Neo gate so only the Neo facade controls whether color resources are applied."
            );
            case CONNECTED_TEXTURES -> new QualityFeatureState(
                featureId,
                QualityOwner.CONTINUITY,
                connectedTexturesAvailability(),
                QualityReloadScope.WORLD_RENDERER,
                connectedTexturesMode() != ConnectedTexturesMode.OFF,
                true,
                "FAST and FANCY currently share one Continuity-backed runtime path on 1.20.4."
            );
            case NATURAL_TEXTURES -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                naturalTexturesAvailability(),
                QualityReloadScope.FULL,
                naturalTexturesEnabled(),
                true,
                "Natural textures is carried by Neo on 1.20.4 by parsing optifine/natural.properties and applying per-quad UV rotation or flipping during baked-model reads."
            );
            case CUSTOM_SKY -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                customSkyAvailability(),
                QualityReloadScope.SKY,
                customSkyEnabled(),
                true,
                "Custom sky is routed to Nuit plus Nuit Interop when those carriers are present."
            );
            case CUSTOM_ITEMS -> new QualityFeatureState(
                featureId,
                QualityOwner.CIT_RESEWN,
                customItemsAvailability(),
                QualityReloadScope.FULL,
                customItemsEnabled(),
                true,
                "Neo stores the classic custom items toggle and forwards it to CIT Resewn when present; full runtime parity still depends on the carrier."
            );
            case CUSTOM_ENTITY_MODELS -> new QualityFeatureState(
                featureId,
                QualityOwner.NEO,
                customEntityModelsAvailability(),
                QualityReloadScope.ENTITY,
                false,
                true,
                "Custom entity models is intentionally unavailable on the current 1.20.4 Neo mainline because the EMF plus ETF path was removed after a confirmed Sodium conflict and negative optimization path."
            );
            case CUSTOM_GUI -> new QualityFeatureState(
                featureId,
                QualityOwner.OPTIGUI,
                customGuiAvailability(),
                QualityReloadScope.FULL,
                customGuiEnabled(),
                true,
                "Custom GUI is carried by OptiGUI behind a Neo gate so only Neo decides whether GUI texture replacement is active."
            );
        };
    }

    private void applyBetterGrass(BetterGrassMode mode, boolean requestReload) {
        betterGrassifyBridge.setBetterGrassMode(mode);
        if (requestReload) {
            reloadCoordinator.request(QualityReloadScope.FULL);
        }
    }

    private void applyBetterSnow(boolean enabled, boolean requestReload) {
        betterGrassifyBridge.setBetterSnowEnabled(enabled);
        if (requestReload) {
            reloadCoordinator.request(QualityReloadScope.FULL);
        }
    }

    private void applyEmissiveTextures(boolean enabled, boolean requestReload) {
        continuityBridge.setEmissiveTexturesEnabled(enabled);
        if (requestReload) {
            reloadCoordinator.request(QualityReloadScope.FULL);
        }
    }

    private void applyRandomEntities(boolean enabled, boolean requestReload) {
    }

    private void applyConnectedTextures(ConnectedTexturesMode mode, boolean requestReload) {
        continuityBridge.setConnectedTexturesEnabled(mode != ConnectedTexturesMode.OFF);
        if (requestReload) {
            connectedTexturesPackSyncPending = true;
            reloadCoordinator.request(QualityReloadScope.FULL);
        }
    }

    private void applyCustomEntityModels(boolean enabled, boolean requestReload) {
    }

    private void applyCustomSky(boolean enabled, boolean requestReload) {
        nuitBridge.setCustomSkyEnabled(enabled);
        nuitInteropBridge.setInteroperabilityEnabled(enabled);
        if (requestReload) {
            reloadCoordinator.request(QualityReloadScope.SKY);
        }
    }

    private void applyCustomItems(boolean enabled, boolean requestReload) {
        citResewnBridge.setEnabled(enabled);
        if (requestReload) {
            reloadCoordinator.request(QualityReloadScope.FULL);
        }
    }

    private static BackendAvailability facadeAvailability(BackendAvailability carrierAvailability) {
        return carrierAvailability == BackendAvailability.AVAILABLE
            ? BackendAvailability.AVAILABLE
            : BackendAvailability.OPTIONAL;
    }

    private void logRuntimeWarnings(Minecraft minecraft) {
        if (
            antialiasingMode() != AntialiasingMode.OFF
            && antialiasingAvailability() == BackendAvailability.UNAVAILABLE
            && !warnedAboutAntialiasingAvailability
        ) {
            warnedAboutAntialiasingAvailability = true;
            LOGGER.log(
                System.Logger.Level.WARNING,
                "NeoOptiFine antialiasing is configured but the runtime reports it as unavailable. The quality slider should remain interactive; check renderer initialization and Iris shader state."
            );
        }

    }

}
