package com.blackmoss.modularthaumaturge.registry;

import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class MTBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModularThaumaturge.MODID);
    public static final Map<String, DeferredHolder<BlockEntityType<?>, BlockEntityType<?>>> BES_BY_ID;

    static {
        Map<String, DeferredHolder<BlockEntityType<?>, BlockEntityType<?>>> map = new LinkedHashMap<>();
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            //noinspection DataFlowIssue
            map.put(kind.id(), REGISTER.register(kind.id(),
                    () -> new BlockEntityType<>(kind.entityFactory(), Set.of(MTBlocks.blockFor(kind.id())), null)));
        }
        BES_BY_ID = Collections.unmodifiableMap(map);
    }

    public static Supplier<BlockEntityType<?>> supplierFor(String id) {
        return () -> byId(id).get();
    }

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> byId(String id) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> holder = BES_BY_ID.get(id);
        if (holder == null) {
            throw new IllegalArgumentException("Unknown Thaumaturge hatch: " + id);
        }
        return holder;
    }
}
