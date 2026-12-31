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
        return MTBlockEntities.byId(kind.id()).get();
    }

    @Override
    public MachineCapability createMachineCapability() {
        boolean vis = kind().capabilityType().equals(MTHatchKinds.VIS);
        return new AuraCapability(this, kind().capabilityType(), vis);
    }
}
