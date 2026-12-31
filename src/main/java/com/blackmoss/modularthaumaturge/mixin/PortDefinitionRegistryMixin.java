package com.blackmoss.modularthaumaturge.mixin;

import cn.howxu.mmcr.api.port.PortDefinitionRegistry;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PortDefinitionRegistry.class)
public final class PortDefinitionRegistryMixin {
    @Inject(method = "freeze", at = @At("HEAD"))
    private static void modularthaumaturge$beforeFreeze(CallbackInfo ci) {
        MTHatchKinds.registerAll();
    }
}
