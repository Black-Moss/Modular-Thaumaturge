package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.internal.port.MachinePort;
import cn.howxu.mmcr.registry.PortKinds;
import cn.howxu.mmcr.util.IOType;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.block.AuraHatchBlockEntity;
import com.blackmoss.modularthaumaturge.block.EssentiaHatchBlockEntity;
import com.blackmoss.modularthaumaturge.mixin.ModBlockEntitiesAccessor;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

public final class MTHatchKinds {
    public static final CapabilityType VIS = new CapabilityType(ModularThaumaturge.id("vis"));
    public static final CapabilityType FLUX = new CapabilityType(ModularThaumaturge.id("flux"));
    public static final CapabilityType ESSENTIA = new CapabilityType(ModularThaumaturge.id("essentia"));

    public static final String VIS_INPUT_BASE = "vis_input_hatch";
    public static final String VIS_OUTPUT_BASE = "vis_output_hatch";
    public static final String FLUX_INPUT_BASE = "flux_input_hatch";
    public static final String FLUX_OUTPUT_BASE = "flux_output_hatch";
    public static final String ESSENTIA_INPUT_BASE = "essentia_input_bus";
    public static final String ESSENTIA_OUTPUT_BASE = "essentia_output_bus";

    public static final int EXTENDED_AURA_DETECTION_TIER = AuraHatchSize.values().length;
    public static final int EXTENDED_ESSENTIA_DETECTION_TIER = EssentiaHatchSize.values().length;

    public static final List<MTHatchKind> ALL;
    public static final Map<String, MTHatchKind> BY_ID;

    private static boolean registered;

    static {
        List<SizeEntry> auraSizes = auraSizes();
        List<SizeEntry> essentiaSizes = essentiaSizes();
        List<MTHatchKind> list = new ArrayList<>();
        addFamily(list, VIS_INPUT_BASE, IOType.INPUT, VIS, MTHatchKinds::createAuraEntity, auraSizes);
        addFamily(list, VIS_OUTPUT_BASE, IOType.OUTPUT, VIS, MTHatchKinds::createAuraEntity, auraSizes);
        addFamily(list, FLUX_INPUT_BASE, IOType.INPUT, FLUX, MTHatchKinds::createAuraEntity, auraSizes);
        addFamily(list, FLUX_OUTPUT_BASE, IOType.OUTPUT, FLUX, MTHatchKinds::createAuraEntity, auraSizes);
        addFamily(list, ESSENTIA_INPUT_BASE, IOType.INPUT, ESSENTIA, MTHatchKinds::createEssentiaEntity, essentiaSizes);
        addFamily(list, ESSENTIA_OUTPUT_BASE, IOType.OUTPUT, ESSENTIA, MTHatchKinds::createEssentiaEntity, essentiaSizes);
        ALL = List.copyOf(list);
        Map<String, MTHatchKind> map = new LinkedHashMap<>();
        for (MTHatchKind kind : ALL) {
            map.put(kind.id(), kind);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    private static List<SizeEntry> auraSizes() {
        List<SizeEntry> sizes = new ArrayList<>();
        for (AuraHatchSize size : AuraHatchSize.values()) {
            sizes.add(new SizeEntry(size.id(), size.capacity(), false, size.ordinal()));
        }
        for (ExtendedAuraHatchSize size : ExtendedAuraHatchSize.values()) {
            sizes.add(new SizeEntry(size.id(), size.capacity(), true, EXTENDED_AURA_DETECTION_TIER));
        }
        return sizes;
    }

    private static List<SizeEntry> essentiaSizes() {
        List<SizeEntry> sizes = new ArrayList<>();
        for (EssentiaHatchSize size : EssentiaHatchSize.values()) {
            sizes.add(new SizeEntry(size.id(), size.capacity(), false, size.ordinal()));
        }
        for (ExtendedEssentiaHatchSize size : ExtendedEssentiaHatchSize.values()) {
            sizes.add(new SizeEntry(size.id(), size.capacity(), true, EXTENDED_ESSENTIA_DETECTION_TIER));
        }
        return sizes;
    }

    private static void addFamily(
            List<MTHatchKind> list,
            String baseId,
            IOType ioType,
            CapabilityType capabilityType,
            BlockEntityType.BlockEntitySupplier<? extends BlockEntity> entityFactory,
            List<SizeEntry> sizes) {
        for (SizeEntry size : sizes) {
            String id = size.extended()
                    ? "extended_" + baseId + "_" + size.id()
                    : ("normal".equals(size.id()) ? baseId : baseId + "_" + size.id());
            list.add(new MTHatchKind(id, baseId, size.id(), size.extended(), ioType, capabilityType,
                    size.capacity(), size.detectionTier(), entityFactory));
        }
    }

    public static MTHatchKind byId(String id) {
        MTHatchKind kind = BY_ID.get(id);
        if (kind == null) {
            throw new IllegalArgumentException("Unknown Thaumaturge hatch: " + id);
        }
        return kind;
    }

    public static synchronized void registerAll() {
        if (registered) return;
        var bes = ModBlockEntitiesAccessor.modularthaumaturge$bes();
        MTBlockEntities.BES_BY_ID.forEach(bes::putIfAbsent);
        for (MTHatchKind kind : ALL) {
            PortKinds.register(kind);
        }
        registered = true;
    }

    private static BlockEntity createAuraEntity(BlockPos pos, BlockState state) {
        return new AuraHatchBlockEntity(pos, state, kindFor(state));
    }

    private static BlockEntity createEssentiaEntity(BlockPos pos, BlockState state) {
        return new EssentiaHatchBlockEntity(pos, state, kindFor(state));
    }

    private static MTHatchKind kindFor(BlockState state) {
        if (!(state.getBlock() instanceof MachinePort port))
            throw new IllegalStateException("Expected a MachinePort block");
        if (!(port.kind() instanceof MTHatchKind kind))
            throw new IllegalStateException("Expected an MTHatchKind");
        return kind;
    }

    private record SizeEntry(String id, long capacity, boolean extended, int detectionTier) {
    }
}
