package com.blackmoss.modularthaumaturge.registry;

import cn.howxu.mmcr.internal.item.InterfaceBlockItem;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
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
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            String name = kind.id();
            map.put(name, ITEMS.register(name, () -> new InterfaceBlockItem(MTBlocks.byId(name).get(),
                    new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ModularThaumaturge.id(name))))));
        }
        ITEMS_BY_ID = Collections.unmodifiableMap(map);
    }

    public static DeferredHolder<Item, Item> byId(String id) {
        DeferredHolder<Item, Item> holder = ITEMS_BY_ID.get(id);
        if (holder == null) {
            throw new IllegalArgumentException("Unknown Thaumaturge hatch item: " + id);
        }
        return holder;
    }
}
