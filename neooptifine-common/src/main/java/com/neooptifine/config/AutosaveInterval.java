package com.neooptifine.config;

public enum AutosaveInterval {
    THIRTY_SECONDS(600),
    THREE_MINUTES(3_600),
    SIX_MINUTES(7_200),
    TWELVE_MINUTES(14_400),
    TWENTY_FOUR_MINUTES(28_800);

    private final int ticks;

    AutosaveInterval(int ticks) {
        this.ticks = ticks;
    }

    public int ticks() {
        return ticks;
    }

    public AutosaveInterval next() {
        AutosaveInterval[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
