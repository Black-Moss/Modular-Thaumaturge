package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.api.capability.CapabilityDirections;
import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.api.capability.type.CapabilityBinding;
import cn.howxu.mmcr.api.port.PortDefinition;
import cn.howxu.mmcr.internal.block.IOPortBlock;
import cn.howxu.mmcr.internal.port.IOPortKind;
import cn.howxu.mmcr.internal.port.PortFamilyDescriptor;
import cn.howxu.mmcr.util.IOType;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

public record MTHatchKind(
        String id,
        IOType ioType,
        CapabilityType capabilityType,
        BlockEntityType.BlockEntitySupplier<? extends BlockEntity> entityFactory
) implements IOPortKind {

    public Identifier familyId() {
        return capabilityType.id();
    }

    @Override
    public PortDefinition definition() {
        CapabilityBinding binding = new CapabilityBinding(
                capabilityType,
                CapabilityDirections.of(ioType),
                context -> {
                    if (!(context.host() instanceof MTHatchBlockEntity port))
                        throw new IllegalStateException("Expected an MTHatchBlockEntity host");
                    return port.createMachineCapability();
                },
                (ignored, tier) -> true,
                false
        );
        return PortDefinition.of(ModularThaumaturge.id(id()), binding);
    }

    @Override
    public List<PortFamilyDescriptor> families() {
        return List.of(new PortFamilyDescriptor(familyId(), ioType, 0, List.of(id())));
    }

    @Override
    public List<Identifier> overlayTextures() {
        return List.of(ModularThaumaturge.id("block/" + id()));
    }

    @Override
    public Block createBlock(BlockBehaviour.Properties properties, Supplier<? extends BlockEntityType<?>> type) {
        return new IOPortBlock(this, type, properties);
    }
}
