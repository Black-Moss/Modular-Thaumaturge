package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.MMCR;
import cn.howxu.mmcr.api.capability.CapabilityDirections;
import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.api.capability.type.CapabilityBinding;
import cn.howxu.mmcr.api.capability.type.CapabilityFactory;
import cn.howxu.mmcr.api.port.PortDefinition;
import cn.howxu.mmcr.api.port.PortTierPolicy;
import cn.howxu.mmcr.internal.block.IOPortBlock;
import cn.howxu.mmcr.internal.port.IOPortKind;
import cn.howxu.mmcr.internal.port.PortFamilyDescriptor;
import cn.howxu.mmcr.util.IOType;
import cn.howxu.mmcr.util.ReadableNumber;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.block.HatchBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

public final class MTHatchKind implements IOPortKind {
    private final String id;
    private final String baseId;
    private final String sizeId;
    private final boolean extended;
    private final IOType ioType;
    private final CapabilityType capabilityType;
    private final long capacity;
    private final int detectionTier;
    private final BlockEntityType.BlockEntitySupplier<? extends BlockEntity> entityFactory;
    private final PortDefinition definition;

    MTHatchKind(
            String id,
            String baseId,
            String sizeId,
            boolean extended,
            IOType ioType,
            CapabilityType capabilityType,
            long capacity,
            int detectionTier,
            BlockEntityType.BlockEntitySupplier<? extends BlockEntity> entityFactory
    ) {
        this.id = id;
        this.baseId = baseId;
        this.sizeId = sizeId;
        this.extended = extended;
        this.ioType = ioType;
        this.capabilityType = capabilityType;
        this.capacity = capacity;
        this.detectionTier = detectionTier;
        this.entityFactory = entityFactory;
        CapabilityFactory factory = context -> {
            if (!(context.host() instanceof HatchBlockEntity port)) {
                throw new IllegalStateException("Expected an MTHatchBlockEntity host");
            }
            return port.createMachineCapability();
        };
        this.definition = PortDefinition.of(ModularThaumaturge.id(id), new CapabilityBinding(
                capabilityType,
                CapabilityDirections.of(ioType),
                factory,
                PortTierPolicy.always(),
                false
        ));
    }

    @Override
    public String id() {
        return id;
    }

    public String baseId() {
        return baseId;
    }

    public String sizeId() {
        return sizeId;
    }

    public boolean extended() {
        return extended;
    }

    @Override
    public IOType ioType() {
        return ioType;
    }

    public CapabilityType capabilityType() {
        return capabilityType;
    }

    public long capacity() {
        return capacity;
    }

    public int detectionTier() {
        return detectionTier;
    }

    @Override
    public BlockEntityType.BlockEntitySupplier<? extends BlockEntity> entityFactory() {
        return entityFactory;
    }

    public ResourceLocation familyId() {
        return capabilityType.id();
    }

    @Override
    public PortDefinition definition() {
        return definition;
    }

    @Override
    public List<PortFamilyDescriptor> families() {
        return List.of(new PortFamilyDescriptor(familyId(), ioType, detectionTier, List.of(baseId)));
    }

    @Override
    public List<ResourceLocation> overlayTextures() {
        String family = capabilityType.id().getPath();
        ResourceLocation base = ModularThaumaturge.id("block/overlay/base/" + family);
        ResourceLocation direction = MMCR.id("block/overlay/direction/" + (ioType == IOType.INPUT ? "input" : "output"));
        ResourceLocation type = ModularThaumaturge.id("block/overlay/type/" + family);
        ResourceLocation tier = extended
                ? MMCR.id("block/overlay/tier/extended/" + sizeId)
                : MMCR.id("block/overlay/tier/" + sizeId);
        return List.of(base, direction, type, tier);
    }

    @Override
    public List<Component> tooltipLines() {
        String amount = ReadableNumber.formatExact(capacity) + (hasVisUnit() ? " vis" : "");
        return List.of(Component.empty()
                .append(Component.translatable("tooltip.mmcr.interface.capacity_label").withStyle(ChatFormatting.RED))
                .append(Component.literal(amount)));
    }

    private boolean hasVisUnit() {
        return !"essentia".equals(capabilityType.id().getPath());
    }

    @Override
    public Block createBlock(BlockBehaviour.Properties properties, Supplier<? extends BlockEntityType<?>> type) {
        return new IOPortBlock(this, type, properties);
    }
}
