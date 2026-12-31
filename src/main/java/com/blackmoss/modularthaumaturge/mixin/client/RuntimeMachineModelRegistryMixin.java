package com.blackmoss.modularthaumaturge.mixin.client;

import cn.howxu.mmcr.client.model.RuntimeBlockModelDefinition;
import cn.howxu.mmcr.client.model.RuntimeMachineModelRegistry;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(RuntimeMachineModelRegistry.class)
public final class RuntimeMachineModelRegistryMixin {

    @Unique
    private static final List<DeferredBlock<Block>> MODULARTHAUMATURGE$PORTS = List.of(
            MTBlocks.VIS_INPUT, MTBlocks.VIS_OUTPUT,
            MTBlocks.FLUX_INPUT, MTBlocks.FLUX_OUTPUT,
            MTBlocks.ESSENTIA_INPUT, MTBlocks.ESSENTIA_OUTPUT);
    @Shadow
    private static Map<Block, RuntimeBlockModelDefinition> definitions;

    @Inject(method = "definitionMap", at = @At("RETURN"))
    private static void modularthaumaturge$addPortDefinitions(
            CallbackInfoReturnable<Map<Block, RuntimeBlockModelDefinition>> cir) {
        Map<Block, RuntimeBlockModelDefinition> original = cir.getReturnValue();
        if (original == null) {
            return;
        }

        Map<Block, RuntimeBlockModelDefinition> merged = null;
        for (DeferredBlock<Block> holder : MODULARTHAUMATURGE$PORTS) {
            if (!holder.isBound()) {
                continue;
            }
            Block block = holder.get();
            if (original.containsKey(block)) {
                continue;
            }
            merged = new LinkedHashMap<>(original);
            RuntimeBlockModelDefinition definition = RuntimeMachineModelRegistryInvoker
                    .modularthaumaturge$definition(BuiltInRegistries.BLOCK.getKey(block).getPath(), block);
            if (definition != null) {
                merged.put(block, definition);
            }
        }
    }
}
