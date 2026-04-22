package com.neooptifine.config;

import java.util.List;

public final class ProjectVersionPolicy {
    private static final List<VersionLine> SUPPORTED_LINES = List.of(
        VersionLine.MC_1_18_X,
        VersionLine.MC_1_19_X,
        VersionLine.MC_1_20_4,
        VersionLine.MC_1_20_5_TO_1_20_6,
        VersionLine.MC_1_21_X,
        VersionLine.MC_1_22_X
    );

    public VersionLine firstImplementationTarget() {
        return VersionLine.MC_1_20_4;
    }

    public List<VersionLine> supportedVersionLines() {
        return SUPPORTED_LINES;
    }
}
