package com.blackmoss.modularthaumaturge.registry;

import cn.howxu.mmcr.internal.block.MachineCasingBlock;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class MTBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ModularThaumaturge.MODID);
    public static final Map<String, DeferredBlock<Block>> BLOCKS_BY_ID;

    public static final DeferredHolder<Block, Block> ADVANCED_ALCHEMICAL_CASING;
    public static final DeferredHolder<Block, Block> ALCHEMICAL_CASING;

    static {
        Map<String, DeferredBlock<Block>> map = new LinkedHashMap<>();
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            map.put(kind.id(), BLOCKS.registerBlock(kind.id(),
                    properties -> kind.createBlock(properties, MTBlockEntities.supplierFor(kind.id())),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL)));
        }
        ADVANCED_ALCHEMICAL_CASING = registerCasing("advanced_alchemical_casing", MachineCasingBlock::new, map);
        ALCHEMICAL_CASING = registerCasing("alchemical_casing", MachineCasingBlock::new, map);
        BLOCKS_BY_ID = Collections.unmodifiableMap(new LinkedHashMap<>(map));
    }

    public static DeferredBlock<Block> byId(String id) {
        DeferredBlock<Block> block = BLOCKS_BY_ID.get(id);
        if (block == null) {
            throw new IllegalArgumentException("Unknown block: " + id);
        }
        return block;
    }

    private static DeferredHolder<Block, Block> registerCasing(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            Map<String, DeferredBlock<Block>> map) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name, factory, BlockBehaviour.Properties.of().mapColor(MapColor.METAL));
        map.put(name, block);
        return block;
    }

    public static Block blockFor(String id) {
        return byId(id).get();
    }
}
