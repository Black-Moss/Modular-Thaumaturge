package com.blackmoss.modularthaumaturge;

import com.blackmoss.modularthaumaturge.data.ModBlockLootSubProvider;
import com.blackmoss.modularthaumaturge.data.ModModelProvider;
import com.blackmoss.modularthaumaturge.data.ModRecipeProvider;
import com.blackmoss.modularthaumaturge.data.lang.EnUsProvider;
import com.blackmoss.modularthaumaturge.data.lang.ZhCnProvider;
import com.blackmoss.modularthaumaturge.data.tag.ModBlockTagsProvider;
import com.blackmoss.modularthaumaturge.data.tag.ModItemTagsProvider;
import com.blackmoss.modularthaumaturge.recipe.MTRequirements;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;
import com.blackmoss.modularthaumaturge.registry.MTCreativeTabs;
import com.blackmoss.modularthaumaturge.registry.MTItems;
import com.mojang.logging.LogUtils;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.slf4j.Logger;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = ModularThaumaturge.MODID)
@Mod(ModularThaumaturge.MODID)
public class ModularThaumaturge {
    public static final String MODID = "modularthaumaturge";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ModularThaumaturge(IEventBus modEventBus, ModContainer modContainer) {
        MTBlocks.BLOCKS.register(modEventBus);
        MTBlockEntities.REGISTER.register(modEventBus);
        MTItems.ITEMS.register(modEventBus);
        MTCreativeTabs.CREATIVE_TAB.register(modEventBus);

        LOGGER.info("Registered Thaumaturge requirements: {}, {}, {}",
                MTRequirements.VIS.id(),
                MTRequirements.FLUX.id(),
                MTRequirements.ESSENTIA.id());
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent.Client event) {
        event.createProvider(EnUsProvider::new);
        event.createProvider(ZhCnProvider::new);

        event.createProvider(ModRecipeProvider.Runner::new);

        event.createProvider(ModItemTagsProvider::new);
        event.createProvider(ModBlockTagsProvider::new);

        event.createProvider(ModModelProvider::new);

        event.createProvider((output, registries) -> new LootTableProvider(
                output,
                Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(
                        ModBlockLootSubProvider::new, LootContextParamSets.BLOCK)),
                registries));
    }
}
