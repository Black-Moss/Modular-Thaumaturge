package com.blackmoss.modularthaumaturge.mixin.kubejs;

import cn.howxu.mmcr.compat.kubejs.MachineBuilderJS;
import com.blackmoss.modularthaumaturge.compat.kubejs.MTPortSelectorsJS;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MachineBuilderJS.class)
public abstract class MachineBuilderJSMixin implements MTPortSelectorsJS {
}
