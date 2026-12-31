package com.blackmoss.modularthaumaturge.mixin.client;

import cn.howxu.mmcr.client.model.RuntimeBlockModelDefinition;
import cn.howxu.mmcr.client.model.RuntimeMachineModelRegistry;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RuntimeMachineModelRegistry.class)
public interface RuntimeMachineModelRegistryInvoker {
    @Invoker("definition")
    static RuntimeBlockModelDefinition modularthaumaturge$definition(String blockName, Block block) {
        throw new AssertionError("Mixin invoker should be applied");
    }
}
