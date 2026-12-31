package com.blackmoss.modularthaumaturge.hatch;

public enum AuraHatchSize {
    TINY("tiny", 1L),
    SMALL("small", 4),
    NORMAL("normal", 6),
    REINFORCED("reinforced", 9),
    BIG("big", 12),
    HUGE("huge", 16),
    LUDICROUS("ludicrous", 32);

    private final String id;
    private final long capacity;

    AuraHatchSize(String id, long capacity) {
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
