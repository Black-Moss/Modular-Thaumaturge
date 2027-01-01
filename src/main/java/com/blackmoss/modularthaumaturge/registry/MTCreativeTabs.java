package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MTCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModularThaumaturge.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MODULARTHAUMATURGE;

    static {
        MODULARTHAUMATURGE = CREATIVE_TAB.register(ModularThaumaturge.MODID, () -> CreativeModeTab.builder()
                .title(Component.translatable("item_group." + ModularThaumaturge.MODID + "." + ModularThaumaturge.MODID))
                .icon(() -> new ItemStack(MTBlocks.byId(MTHatchKinds.ESSENTIA_INPUT_BASE).get()))
                .displayItems((parameters, output) -> {
                    output.accept(MTBlocks.ALCHEMICAL_CASING.get());
                    output.accept(MTBlocks.ADVANCED_ALCHEMICAL_CASING.get());
                    for (MTHatchKind kind : MTHatchKinds.ALL) {
                        output.accept(MTBlocks.byId(kind.id()).get());
                    }
                })
                .build());
    }
}
