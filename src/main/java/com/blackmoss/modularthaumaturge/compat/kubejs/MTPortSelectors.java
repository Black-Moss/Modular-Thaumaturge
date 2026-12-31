package com.blackmoss.modularthaumaturge.compat.kubejs;

import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.api.machine.BlockPredicate;
import cn.howxu.mmcr.util.IOType;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;

import java.util.List;

public final class MTPortSelectors {
    public static BlockPredicate anyOf(CapabilityType capabilityType, IOType ioType) {
        List<BlockPredicate> predicates = MTHatchKinds.ALL.stream()
                .filter(kind -> kind.capabilityType().equals(capabilityType) && kind.ioType() == ioType)
                .map(kind -> (BlockPredicate) new BlockPredicate.DeferredBlock(MTBlocks.byId(kind.id())))
                .toList();
        return new BlockPredicate.AnyOf(predicates);
    }

    public static BlockPredicate anyOfEssentiaInput() {
        return anyOf(MTHatchKinds.ESSENTIA, IOType.INPUT);
    }

    public static BlockPredicate anyOfEssentiaOutput() {
        return anyOf(MTHatchKinds.ESSENTIA, IOType.OUTPUT);
    }

    public static BlockPredicate anyOfEssentiaPorts() {
        return new BlockPredicate.AnyOf(List.of(anyOfEssentiaInput(), anyOfEssentiaOutput()));
    }

    public static BlockPredicate anyOfVisInput() {
        return anyOf(MTHatchKinds.VIS, IOType.INPUT);
    }

    public static BlockPredicate anyOfVisOutput() {
        return anyOf(MTHatchKinds.VIS, IOType.OUTPUT);
    }

    public static BlockPredicate anyOfVisPorts() {
        return new BlockPredicate.AnyOf(List.of(anyOfVisInput(), anyOfVisOutput()));
    }

    public static BlockPredicate anyOfFluxInput() {
        return anyOf(MTHatchKinds.FLUX, IOType.INPUT);
    }

    public static BlockPredicate anyOfFluxOutput() {
        return anyOf(MTHatchKinds.FLUX, IOType.OUTPUT);
    }

    public static BlockPredicate anyOfFluxPorts() {
        return new BlockPredicate.AnyOf(List.of(anyOfFluxInput(), anyOfFluxOutput()));
    }
}
