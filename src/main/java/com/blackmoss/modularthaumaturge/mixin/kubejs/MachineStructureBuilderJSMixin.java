package com.blackmoss.modularthaumaturge.mixin.kubejs;

import cn.howxu.mmcr.compat.kubejs.MachineStructureBuilderJS;
import com.blackmoss.modularthaumaturge.compat.kubejs.MTPortSelectorsJS;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MachineStructureBuilderJS.class)
public abstract class MachineStructureBuilderJSMixin implements MTPortSelectorsJS {
}
