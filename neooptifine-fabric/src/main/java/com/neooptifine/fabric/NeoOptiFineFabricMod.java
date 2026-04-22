package com.neooptifine.fabric;

import com.neooptifine.bootstrap.NeoOptiFineBootstrap;
import com.neooptifine.config.ProjectVersionPolicy;
import net.fabricmc.api.ModInitializer;

public final class NeoOptiFineFabricMod implements ModInitializer {
    private final NeoOptiFineBootstrap bootstrap = new NeoOptiFineBootstrap(
        new ProjectVersionPolicy(),
        new FabricClassicUiNavigator()
    );

    @Override
    public void onInitialize() {
        bootstrap.initialize();
    }
}
