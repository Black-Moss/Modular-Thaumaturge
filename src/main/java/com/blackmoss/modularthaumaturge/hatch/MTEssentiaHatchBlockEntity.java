package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.api.capability.MachineCapability;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class MTEssentiaHatchBlockEntity extends MTHatchBlockEntity {
    public MTEssentiaHatchBlockEntity(BlockPos pos, BlockState state, MTHatchKind kind) {
        super(typeFor(kind), pos, state, kind);
    }

    private static BlockEntityType<?> typeFor(MTHatchKind kind) {
        return switch (kind.id()) {
            case "essentia_input_bus" -> MTBlockEntities.ESSENTIA_INPUT.get();
            case "essentia_output_bus" -> MTBlockEntities.ESSENTIA_OUTPUT.get();
            default -> throw new IllegalArgumentException("Not an essentia bus: " + kind.id());
        };
    }

    @Override
    public MachineCapability createMachineCapability() {
        return new EssentiaCapability(this, kind().capabilityType());
    }
}
