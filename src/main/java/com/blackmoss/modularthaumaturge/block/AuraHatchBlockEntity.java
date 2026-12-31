package com.blackmoss.modularthaumaturge.block;

import cn.howxu.mmcr.api.capability.MachineCapability;
import com.blackmoss.modularthaumaturge.hatch.AuraCapability;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class AuraHatchBlockEntity extends HatchBlockEntity {
    public AuraHatchBlockEntity(BlockPos pos, BlockState state, MTHatchKind kind) {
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
