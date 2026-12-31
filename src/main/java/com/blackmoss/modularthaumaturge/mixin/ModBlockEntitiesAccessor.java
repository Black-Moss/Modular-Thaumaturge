package com.blackmoss.modularthaumaturge.mixin;

import cn.howxu.mmcr.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.LinkedHashMap;

@Mixin(ModBlockEntities.class)
public interface ModBlockEntitiesAccessor {
    @Accessor("BES")
    static LinkedHashMap<String, DeferredHolder<BlockEntityType<?>, BlockEntityType<?>>> modularthaumaturge$bes() {
        throw new AssertionError("Mixin accessor should be applied");
    }
}
