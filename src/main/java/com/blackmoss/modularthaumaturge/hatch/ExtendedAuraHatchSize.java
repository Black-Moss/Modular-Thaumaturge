package com.blackmoss.modularthaumaturge.hatch;

public enum ExtendedAuraHatchSize {
    BASIC("basic", 8L),
    ADVANCED("advanced", 16L),
    REINFORCED("reinforced", 24L),
    ULTIMATE("ultimate", 32L);

    private final String id;
    private final long capacity;

    ExtendedAuraHatchSize(String id, long capacity) {
        this.id = id;
        this.capacity = capacity;
    }

    public String id() {
        return id;
    }

    public long capacity() {
        return capacity;
    }
}
