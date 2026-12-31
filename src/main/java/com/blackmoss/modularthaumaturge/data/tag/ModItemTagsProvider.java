package com.blackmoss.modularthaumaturge.data.tag;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.blackmoss.modularthaumaturge.registry.MTItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public final class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, ModularThaumaturge.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            Item item = MTItems.byId(kind.id()).get();
            for (Identifier tagId : HatchTags.tagIds(kind)) {
                tag(TagKey.create(Registries.ITEM, tagId)).add(item);
            }
        }
    }

    @Override
    public @NonNull String getName() {
        return "Modular Thaumaturge Item Tags";
    }
}
