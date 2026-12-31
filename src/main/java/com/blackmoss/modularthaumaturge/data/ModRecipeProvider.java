package com.blackmoss.modularthaumaturge.data;

import com.blackmoss.lazycat.recipe.LazyCatRecipeProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public final class ModRecipeProvider extends LazyCatRecipeProvider {
    private ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output, ModularThaumaturge.MODID);
    }

    @Override
    protected void addRecipes() {

    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries, @NonNull RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public @NonNull String getName() {
            return "Modular Thaumaturge by Lazy Cat";
        }
    }
}