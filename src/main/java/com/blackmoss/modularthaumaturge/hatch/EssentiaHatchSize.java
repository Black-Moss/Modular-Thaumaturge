package com.blackmoss.modularthaumaturge.hatch;

public enum EssentiaHatchSize {
    TINY("tiny", 10L),
    SMALL("small", 40L),
    NORMAL("normal", 80L),
    REINFORCED("reinforced", 160L),
    BIG("big", 320L),
    HUGE("huge", 640L),
    LUDICROUS("ludicrous", 1280L),
    VACUUM("vacuum", 2560L);

    private final String id;
    private final long capacity;

    EssentiaHatchSize(String id, long capacity) {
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
