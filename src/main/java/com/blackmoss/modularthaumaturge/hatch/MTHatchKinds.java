package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.api.port.MachinePort;
import cn.howxu.mmcr.registry.PortKinds;
import cn.howxu.mmcr.util.IOType;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.mixin.ModBlockEntitiesAccessor;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class MTHatchKinds {
    public static final CapabilityType VIS = new CapabilityType(ModularThaumaturge.id("vis"));
    public static final CapabilityType FLUX = new CapabilityType(ModularThaumaturge.id("flux"));
    public static final CapabilityType ESSENTIA = new CapabilityType(ModularThaumaturge.id("essentia"));

    public static final MTHatchKind VIS_INPUT = new MTHatchKind(
            "vis_input_hatch", IOType.INPUT, VIS,
            MTHatchKinds::createAuraEntity);
    public static final MTHatchKind VIS_OUTPUT = new MTHatchKind(
            "vis_output_hatch", IOType.OUTPUT, VIS,
            MTHatchKinds::createAuraEntity);
    public static final MTHatchKind FLUX_INPUT = new MTHatchKind(
            "flux_input_hatch", IOType.INPUT, FLUX,
            MTHatchKinds::createAuraEntity);
    public static final MTHatchKind FLUX_OUTPUT = new MTHatchKind(
            "flux_output_hatch", IOType.OUTPUT, FLUX,
            MTHatchKinds::createAuraEntity);
    public static final MTHatchKind ESSENTIA_INPUT = new MTHatchKind(
            "essentia_input_bus", IOType.INPUT, ESSENTIA,
            MTHatchKinds::createEssentiaEntity);
    public static final MTHatchKind ESSENTIA_OUTPUT = new MTHatchKind(
            "essentia_output_bus", IOType.OUTPUT, ESSENTIA,
            MTHatchKinds::createEssentiaEntity);

    public static final List<MTHatchKind> ALL = List.of(
            VIS_INPUT, VIS_OUTPUT,
            FLUX_INPUT, FLUX_OUTPUT,
            ESSENTIA_INPUT, ESSENTIA_OUTPUT);

    private static boolean registered;

    public static synchronized void registerAll() {
        if (registered) return;
        var bes = ModBlockEntitiesAccessor.modularthaumaturge$bes();
        bes.put(VIS_INPUT.id(), MTBlockEntities.VIS_INPUT);
        bes.put(VIS_OUTPUT.id(), MTBlockEntities.VIS_OUTPUT);
        bes.put(FLUX_INPUT.id(), MTBlockEntities.FLUX_INPUT);
        bes.put(FLUX_OUTPUT.id(), MTBlockEntities.FLUX_OUTPUT);
        bes.put(ESSENTIA_INPUT.id(), MTBlockEntities.ESSENTIA_INPUT);
        bes.put(ESSENTIA_OUTPUT.id(), MTBlockEntities.ESSENTIA_OUTPUT);
        for (MTHatchKind kind : ALL) {
            PortKinds.register(kind);
        }
        registered = true;
    }

    private static BlockEntity createAuraEntity(BlockPos pos, BlockState state) {
        return new MTAuraHatchBlockEntity(pos, state, kindFor(state));
    }

    private static BlockEntity createEssentiaEntity(BlockPos pos, BlockState state) {
        return new MTEssentiaHatchBlockEntity(pos, state, kindFor(state));
    }

    private static MTHatchKind kindFor(BlockState state) {
        if (!(state.getBlock() instanceof MachinePort port))
            throw new IllegalStateException("Expected a MachinePort block");
        if (!(port.kind() instanceof MTHatchKind kind))
            throw new IllegalStateException("Expected an MTHatchKind");
        return kind;
    }
}
