package com.neooptifine.config;

public enum VersionLine {
    MC_1_18_X("1.18.x", 17),
    MC_1_19_X("1.19.x", 17),
    MC_1_20_4("1.20.4", 17),
    MC_1_20_5_TO_1_20_6("1.20.5-1.20.6", 21),
    MC_1_21_X("1.21.x", 21),
    MC_1_22_X("1.22.x", 21);

    private final String displayName;
    private final int javaBaseline;

    VersionLine(String displayName, int javaBaseline) {
        this.displayName = displayName;
        this.javaBaseline = javaBaseline;
    }

    public String displayName() {
        return displayName;
    }

    public int javaBaseline() {
        return javaBaseline;
    }
}
