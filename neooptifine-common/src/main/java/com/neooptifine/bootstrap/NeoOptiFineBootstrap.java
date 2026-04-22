package com.neooptifine.bootstrap;

import com.neooptifine.config.ProjectVersionPolicy;
import com.neooptifine.ui.ClassicUiNavigator;

/**
 * Shared bootstrap entrypoint for runtime initialization that should remain stable
 * across version lines.
 */
public final class NeoOptiFineBootstrap {
    public static final String MOD_ID = "neooptifine";
    private static final System.Logger LOGGER = System.getLogger(MOD_ID);

    private final ProjectVersionPolicy versionPolicy;
    private final ClassicUiNavigator navigator;

    public NeoOptiFineBootstrap(ProjectVersionPolicy versionPolicy, ClassicUiNavigator navigator) {
        this.versionPolicy = versionPolicy;
        this.navigator = navigator;
    }

    public void initialize() {
        LOGGER.log(
            System.Logger.Level.INFO,
            "Bootstrapping NeoOptiFine for first target {0} with {1} support lines.",
            versionPolicy.firstImplementationTarget().displayName(),
            Integer.toString(versionPolicy.supportedVersionLines().size())
        );
    }

    public ProjectVersionPolicy versionPolicy() {
        return versionPolicy;
    }

    public ClassicUiNavigator navigator() {
        return navigator;
    }
}
