package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MTCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModularThaumaturge.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MODULARTHAUMATURGE =
            CREATIVE_TAB.register(ModularThaumaturge.MODID, () -> CreativeModeTab.builder()
                    .title(Component.translatable("item_group." + ModularThaumaturge.MODID + "." + ModularThaumaturge.MODID))
                    .icon(() -> new ItemStack(MTBlocks.ESSENTIA_INPUT.get()))
                    .displayItems((_, output) -> {
                        output.accept(MTBlocks.VIS_INPUT.get());
                        output.accept(MTBlocks.VIS_OUTPUT.get());
                        output.accept(MTBlocks.FLUX_INPUT.get());
                        output.accept(MTBlocks.FLUX_OUTPUT.get());
                        output.accept(MTBlocks.ESSENTIA_INPUT.get());
                        output.accept(MTBlocks.ESSENTIA_OUTPUT.get());
                    })
                    .build());
}
