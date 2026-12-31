package com.blackmoss.modularthaumaturge.data.tag;

import cn.howxu.mmcr.registry.ModBlocks;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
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
        tag(ModBlocks.BASIC_CASING_CTM).add(MTBlocks.ALCHEMICAL_CASING.get(), MTBlocks.ADVANCED_ALCHEMICAL_CASING.get());
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            Block block = MTBlocks.byId(kind.id()).get();
            for (Identifier tagId : HatchTags.tagIds(kind)) {
                tag(TagKey.create(Registries.BLOCK, tagId)).add(block);
            }
        }
    }

    @Override
    public @NonNull String getName() {
        return "Modular Thaumaturge Block Tags";
    }
}
