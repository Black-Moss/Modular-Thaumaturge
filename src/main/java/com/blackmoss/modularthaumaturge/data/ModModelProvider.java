package com.blackmoss.modularthaumaturge.data;

import com.blackmoss.lazycat.model.LazyCatModelProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

import java.util.stream.Stream;

public class ModModelProvider extends LazyCatModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, ModularThaumaturge.MODID);
    }

    @Override
    protected @NonNull Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected @NonNull Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected void addModels() {
    }

    @Override
    public @NonNull String getName() {
        return "Modular Thaumaturge";
    }
}
