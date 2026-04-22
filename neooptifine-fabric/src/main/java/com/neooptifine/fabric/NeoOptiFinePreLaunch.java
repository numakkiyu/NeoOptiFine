package com.neooptifine.fabric;

import com.neooptifine.fabric.logging.EmbeddedBackendLogPrefixInstaller;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class NeoOptiFinePreLaunch implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        EmbeddedBackendLogPrefixInstaller.install();
    }
}
