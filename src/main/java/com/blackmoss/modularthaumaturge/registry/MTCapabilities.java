package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTEssentiaHatchBlockEntity;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectCapabilities;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = ModularThaumaturge.MODID)
public final class MTCapabilities {
    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            if (!MTHatchKinds.ESSENTIA.equals(kind.capabilityType())) continue;
            BlockEntityType<?> type = MTBlockEntities.byId(kind.id()).get();
            event.registerBlockEntity(EssentiaCapabilities.TRANSPORT, type,
                    (be, ignored) -> be instanceof MTEssentiaHatchBlockEntity hatch ? hatch : null);
            event.registerBlockEntity(EssentiaCapabilities.STORAGE, type,
                    (be, side) -> side != null && be instanceof MTEssentiaHatchBlockEntity hatch ? hatch.storage() : null);
            event.registerBlockEntity(AspectCapabilities.CONTAINER, type,
                    (be, _) -> be instanceof MTEssentiaHatchBlockEntity hatch ? hatch : null);
        }
    }
}
