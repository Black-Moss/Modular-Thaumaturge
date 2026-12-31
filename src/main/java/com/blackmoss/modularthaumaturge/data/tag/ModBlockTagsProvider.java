package com.blackmoss.modularthaumaturge.data.tag;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public final class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, ModularThaumaturge.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {

    }

    @Override
    public @NonNull String getName() {
        return "Modular Thaumaturge Block Tags";
    }
}
