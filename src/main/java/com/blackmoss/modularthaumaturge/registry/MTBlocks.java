package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MTBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ModularThaumaturge.MODID);
    public static final Map<String, DeferredBlock<Block>> BLOCKS_BY_ID;

    static {
        Map<String, DeferredBlock<Block>> map = new LinkedHashMap<>();
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            map.put(kind.id(), BLOCKS.registerBlock(kind.id(),
                    properties -> kind.createBlock(properties, MTBlockEntities.supplierFor(kind.id())),
                    properties -> properties.mapColor(MapColor.METAL)));
        }
        BLOCKS_BY_ID = Collections.unmodifiableMap(map);
    }

    public static DeferredBlock<Block> byId(String id) {
        DeferredBlock<Block> block = BLOCKS_BY_ID.get(id);
        if (block == null) {
            throw new IllegalArgumentException("Unknown Thaumaturge hatch: " + id);
        }
        return block;
    }

    public static Block blockFor(String id) {
        return byId(id).get();
    }
}
