package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.api.capability.MachineCapability;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class MTAuraHatchBlockEntity extends MTHatchBlockEntity {
    public MTAuraHatchBlockEntity(BlockPos pos, BlockState state, MTHatchKind kind) {
        super(typeFor(kind), pos, state, kind);
    }

    private static BlockEntityType<?> typeFor(MTHatchKind kind) {
        return switch (kind.id()) {
            case "vis_input_hatch" -> MTBlockEntities.VIS_INPUT.get();
            case "vis_output_hatch" -> MTBlockEntities.VIS_OUTPUT.get();
            case "flux_input_hatch" -> MTBlockEntities.FLUX_INPUT.get();
            case "flux_output_hatch" -> MTBlockEntities.FLUX_OUTPUT.get();
            default -> throw new IllegalArgumentException("Not an aura hatch: " + kind.id());
        };
    }

    @Override
    public MachineCapability createMachineCapability() {
        boolean vis = kind().capabilityType().equals(MTHatchKinds.VIS);
        return new AuraCapability(this, kind().capabilityType(), vis);
    }
}
