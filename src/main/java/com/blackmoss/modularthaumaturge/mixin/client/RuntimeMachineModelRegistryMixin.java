package com.blackmoss.modularthaumaturge.mixin.client;

import cn.howxu.mmcr.client.model.RuntimeBlockModelDefinition;
import cn.howxu.mmcr.client.model.RuntimeMachineModelRegistry;
import cn.howxu.mmcr.registry.ModBlocks;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(RuntimeMachineModelRegistry.class)
public final class RuntimeMachineModelRegistryMixin {
    @Shadow
    private static Map<Block, RuntimeBlockModelDefinition> definitions;

    @Inject(method = "definitionMap", at = @At("RETURN"), cancellable = true)
    private static void modularthaumaturge$addPortDefinitions(
            CallbackInfoReturnable<Map<Block, RuntimeBlockModelDefinition>> cir) {
        Map<Block, RuntimeBlockModelDefinition> original = cir.getReturnValue();
        if (original == null || MTBlocks.BLOCKS_BY_ID.isEmpty()) {
            return;
        }
        DeferredBlock<Block> first = MTBlocks.BLOCKS_BY_ID.values().iterator().next();
        if (first.isBound() && original.containsKey(first.get())) {
            return;
        }

        Map<Block, RuntimeBlockModelDefinition> merged = new LinkedHashMap<>(original);
        for (DeferredBlock<Block> holder : MTBlocks.BLOCKS_BY_ID.values()) {
            if (!holder.isBound()) {
                continue;
            }
            Block block = holder.get();
            if (merged.containsKey(block)) {
                continue;
            }
            RuntimeBlockModelDefinition definition = RuntimeMachineModelRegistryInvoker
                    .modularthaumaturge$definition(BuiltInRegistries.BLOCK.getKey(block).getPath(), block);
            if (definition != null) {
                merged.put(block, definition);
            }
        }

        Map<Block, RuntimeBlockModelDefinition> result = java.util.Collections.unmodifiableMap(merged);
        boolean mmcrBound = ModBlocks.BLOCKS.values().stream().allMatch(DeferredHolder::isBound);
        if (mmcrBound) {
            definitions = result;
        }
        cir.setReturnValue(result);
    }
}
