package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class MTBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModularThaumaturge.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> VIS_INPUT = register(MTHatchKinds.VIS_INPUT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> VIS_OUTPUT = register(MTHatchKinds.VIS_OUTPUT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FLUX_INPUT = register(MTHatchKinds.FLUX_INPUT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FLUX_OUTPUT = register(MTHatchKinds.FLUX_OUTPUT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ESSENTIA_INPUT = register(MTHatchKinds.ESSENTIA_INPUT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ESSENTIA_OUTPUT = register(MTHatchKinds.ESSENTIA_OUTPUT);

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> register(MTHatchKind kind) {
        return REGISTER.register(kind.id(), () -> new BlockEntityType<>(kind.entityFactory(), MTBlocks.blockFor(kind.id())));
    }

    public static Supplier<BlockEntityType<?>> supplierFor(String id) {
        return () -> byId(id).get();
    }

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> byId(String id) {
        return switch (id) {
            case "vis_input_hatch" -> VIS_INPUT;
            case "vis_output_hatch" -> VIS_OUTPUT;
            case "flux_input_hatch" -> FLUX_INPUT;
            case "flux_output_hatch" -> FLUX_OUTPUT;
            case "essentia_input_bus" -> ESSENTIA_INPUT;
            case "essentia_output_bus" -> ESSENTIA_OUTPUT;
            default -> throw new IllegalArgumentException("Unknown Thaumaturge hatch: " + id);
        };
    }
}
