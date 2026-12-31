package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MTBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ModularThaumaturge.MODID);

    public static final DeferredBlock<Block> VIS_INPUT = register(MTHatchKinds.VIS_INPUT);
    public static final DeferredBlock<Block> VIS_OUTPUT = register(MTHatchKinds.VIS_OUTPUT);
    public static final DeferredBlock<Block> FLUX_INPUT = register(MTHatchKinds.FLUX_INPUT);
    public static final DeferredBlock<Block> FLUX_OUTPUT = register(MTHatchKinds.FLUX_OUTPUT);
    public static final DeferredBlock<Block> ESSENTIA_INPUT = register(MTHatchKinds.ESSENTIA_INPUT);
    public static final DeferredBlock<Block> ESSENTIA_OUTPUT = register(MTHatchKinds.ESSENTIA_OUTPUT);

    private static DeferredBlock<Block> register(MTHatchKind kind) {
        return BLOCKS.registerBlock(kind.id(),
                properties -> kind.createBlock(properties, MTBlockEntities.supplierFor(kind.id())),
                properties -> properties.mapColor(MapColor.METAL));
    }

    public static DeferredBlock<Block> byId(String id) {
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

    public static Block blockFor(String id) {
        return byId(id).get();
    }
}
