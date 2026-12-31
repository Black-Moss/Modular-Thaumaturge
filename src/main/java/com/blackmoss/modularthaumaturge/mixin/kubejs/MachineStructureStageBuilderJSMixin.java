package com.blackmoss.modularthaumaturge.mixin.kubejs;

import cn.howxu.mmcr.compat.kubejs.MachineStructureStageBuilderJS;
import com.blackmoss.modularthaumaturge.compat.kubejs.MTPortSelectorsJS;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MachineStructureStageBuilderJS.class)
public abstract class MachineStructureStageBuilderJSMixin implements MTPortSelectorsJS {
}
