package com.blackmoss.modularthaumaturge.registry;

import cn.howxu.mmcr.internal.item.InterfaceBlockItem;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MTItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModularThaumaturge.MODID);

    public static final DeferredHolder<Item, Item> VIS_INPUT =
            register(MTHatchKinds.VIS_INPUT.id(), MTBlocks.VIS_INPUT);
    public static final DeferredHolder<Item, Item> VIS_OUTPUT =
            register(MTHatchKinds.VIS_OUTPUT.id(), MTBlocks.VIS_OUTPUT);
    public static final DeferredHolder<Item, Item> FLUX_INPUT =
            register(MTHatchKinds.FLUX_INPUT.id(), MTBlocks.FLUX_INPUT);
    public static final DeferredHolder<Item, Item> FLUX_OUTPUT =
            register(MTHatchKinds.FLUX_OUTPUT.id(), MTBlocks.FLUX_OUTPUT);
    public static final DeferredHolder<Item, Item> ESSENTIA_INPUT =
            register(MTHatchKinds.ESSENTIA_INPUT.id(), MTBlocks.ESSENTIA_INPUT);
    public static final DeferredHolder<Item, Item> ESSENTIA_OUTPUT =
            register(MTHatchKinds.ESSENTIA_OUTPUT.id(), MTBlocks.ESSENTIA_OUTPUT);


    private static DeferredHolder<Item, Item> register(String name, DeferredBlock<?> block) {
        return ITEMS.register(name, () -> new InterfaceBlockItem(block.get(),
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ModularThaumaturge.id(name)))));
    }
}
