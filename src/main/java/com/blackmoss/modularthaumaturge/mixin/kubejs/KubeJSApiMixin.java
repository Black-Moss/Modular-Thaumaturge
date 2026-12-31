package com.blackmoss.modularthaumaturge.mixin.kubejs;

import cn.howxu.mmcr.compat.kubejs.KubeJSApi;
import com.blackmoss.modularthaumaturge.compat.kubejs.MTPortSelectorsJS;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(KubeJSApi.class)
public abstract class KubeJSApiMixin implements MTPortSelectorsJS {
}
