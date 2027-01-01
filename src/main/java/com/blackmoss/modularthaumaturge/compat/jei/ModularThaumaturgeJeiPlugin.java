package com.blackmoss.modularthaumaturge.compat.jei;

import cn.howxu.mmcr.compat.jei.JeiIngredientAdapterRegistry;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;

@JeiPlugin
public final class ModularThaumaturgeJeiPlugin implements IModPlugin {
    @Override
    public @NonNull ResourceLocation getPluginUid() {
        return ModularThaumaturge.id("jei");
    }

    @Override
    public void registerCategories(@NonNull IRecipeCategoryRegistration registration) {
        JeiIngredientAdapterRegistry.register(EssentiaJeiAdapter.INSTANCE);
    }
}
