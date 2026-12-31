package com.blackmoss.modularthaumaturge.hatch;

public enum ExtendedEssentiaHatchSize {
    BASIC("basic", 8),
    ADVANCED("advanced", 16),
    REINFORCED("reinforced", 24),
    ULTIMATE("ultimate", 32);

    private final String id;
    private final long capacity;

    ExtendedEssentiaHatchSize(String id, long capacity) {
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
