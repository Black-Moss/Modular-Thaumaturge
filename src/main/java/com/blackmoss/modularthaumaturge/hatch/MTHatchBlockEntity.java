package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.api.capability.CapabilitySnapshot;
import cn.howxu.mmcr.api.capability.MachineCapability;
import cn.howxu.mmcr.internal.tile.IOPortBlockEntity;
import cn.howxu.mmcr.util.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public abstract class MTHatchBlockEntity extends IOPortBlockEntity {
    private final MTHatchKind _kind;
    private final CapabilitySnapshot _snapshot;

    protected MTHatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MTHatchKind kind) {
        super(type, pos, state);
        _kind = kind;
        _snapshot = new CapabilitySnapshot(List.of(createCapability(kind.definition().bindings().getFirst())));
    }

    @Override
    public IOType ioType() {
        return _kind.ioType();
    }

    @Override
    public MTHatchKind kind() {
        return _kind;
    }

    @Override
    public CapabilitySnapshot capabilitySnapshot() {
        return _snapshot;
    }

    public long capacity() {
        return _kind.capacity();
    }

    public abstract MachineCapability createMachineCapability();
}
