package com.blackmoss.modularthaumaturge.data;

import com.blackmoss.lazycat.model.LazyCatModelProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import net.minecraft.data.PackOutput;
import org.jspecify.annotations.NonNull;

public class ModModelProvider extends LazyCatModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, ModularThaumaturge.MODID);
    }


    @Override
    protected void addModels() {

    }

    @Override
    public @NonNull String getName() {
        return "Modular Thaumaturge";
    }
}
