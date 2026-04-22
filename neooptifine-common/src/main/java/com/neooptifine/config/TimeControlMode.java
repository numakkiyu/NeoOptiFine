package com.neooptifine.config;

public enum TimeControlMode {
    DEFAULT(Long.MIN_VALUE),
    DAY_ONLY(6_000L),
    NIGHT_ONLY(18_000L);

    private final long fixedTime;

    TimeControlMode(long fixedTime) {
        this.fixedTime = fixedTime;
    }

    public boolean overridesWorldTime() {
        return this != DEFAULT;
    }

    public long fixedTime() {
        return fixedTime;
    }

    public TimeControlMode next() {
        TimeControlMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
