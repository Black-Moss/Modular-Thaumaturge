package com.blackmoss.modularthaumaturge.data.tag;

import cn.howxu.mmcr.MMCR;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.List;

public final class HatchTags {
    public static List<ResourceLocation> tagIds(MTHatchKind kind) {
        String family = kind.familyId().getPath();
        String direction = kind.ioType().getSerializedName();
        String mmcrPrefix = kind.familyId().getNamespace() + "_" + family;

        var tags = new LinkedHashSet<ResourceLocation>();
        tags.add(MMCR.id("ports"));
        tags.add(MMCR.id("machines"));
        tags.add(MMCR.id(mmcrPrefix + "_ports"));
        tags.add(MMCR.id(mmcrPrefix + "_" + direction + "_ports"));
        return List.copyOf(tags);
    }
}
