package com.blackmoss.modularthaumaturge.compat.jei;

import cn.howxu.mmcr.api.recipe.requirement.MachineRequirement;
import cn.howxu.mmcr.compat.jei.JeiDisplayEntry;
import cn.howxu.mmcr.compat.jei.JeiIngredientAdapter;
import cn.howxu.mmcr.compat.jei.RecipeIoEntry;
import com.blackmoss.modularthaumaturge.recipe.MTRequirements;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientRenderer;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientType;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Optional;

public final class EssentiaJeiAdapter implements JeiIngredientAdapter {
    public static final EssentiaJeiAdapter INSTANCE = new EssentiaJeiAdapter();

    @Override
    public ResourceLocation typeId() {
        return MTRequirements.ESSENTIA.id();
    }

    @Override
    public IIngredientType<?> ingredientType() {
        return AspectIngredientType.INSTANCE;
    }

    @Override
    public Optional<JeiDisplayEntry> display(RecipeIoEntry entry) {
        if (!(entry.value() instanceof MachineRequirement requirement)) return Optional.empty();
        MTRequirements.EssentiaPayload payload = MTRequirements.ESSENTIA.payload(requirement.publicView()).orElse(null);
        if (payload == null || payload.aspects().isEmpty()) return Optional.empty();
        List<AspectInstance> ingredients = payload.aspects().entries();
        return Optional.of(new JeiDisplayEntry(entry.role(), typeId(), ingredientType(),
                ingredients, (int) Math.min(entry.amount(), Integer.MAX_VALUE), entry.chance(),
                AspectIngredientRenderer.INSTANCE, false));
    }

    @Override
    public Optional<IRecipeTransferHandler<?, ?>> transferHandler() {
        return Optional.empty();
    }
}
