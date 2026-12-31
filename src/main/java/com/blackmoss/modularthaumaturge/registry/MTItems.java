package com.blackmoss.modularthaumaturge.registry;

import cn.howxu.mmcr.internal.item.InterfaceBlockItem;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MTItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModularThaumaturge.MODID);
    public static final Map<String, DeferredHolder<Item, Item>> ITEMS_BY_ID;

    static {
        Map<String, DeferredHolder<Item, Item>> map = new LinkedHashMap<>();
        MTBlocks.BLOCKS_BY_ID.forEach((name, block) -> map.put(name, registerBlockItem(name, block)));
        ITEMS_BY_ID = Collections.unmodifiableMap(map);
    }

    private static DeferredHolder<Item, Item> registerBlockItem(String name, DeferredBlock<Block> block) {
        return ITEMS.register(name, () -> new InterfaceBlockItem(block.get(),
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ModularThaumaturge.id(name)))));
    }

    public static DeferredHolder<Item, Item> byId(String id) {
        DeferredHolder<Item, Item> holder = ITEMS_BY_ID.get(id);
        if (holder == null) {
            throw new IllegalArgumentException("Unknown Thaumaturge hatch item: " + id);
        }
        return holder;
    }
}
