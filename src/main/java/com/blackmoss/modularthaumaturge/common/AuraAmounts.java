package com.blackmoss.modularthaumaturge.common;

public final class AuraAmounts {
    public static final long SCALE = 1000L;

    public static long toMilli(float amount) {
        return Math.round((double) amount * SCALE);
    }

    public static float toAura(long milli) {
        return (float) milli / SCALE;
    }
}
