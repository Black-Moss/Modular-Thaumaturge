package com.blackmoss.modularthaumaturge.data.lang;

import com.blackmoss.lazycat.lang.LazyCatLanguageProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;
import com.blackmoss.modularthaumaturge.registry.MTCreativeTabs;
import com.blackmoss.modularthaumaturge.registry.MTItems;
import net.minecraft.data.PackOutput;

public class ZhCnProvider extends LazyCatLanguageProvider {
    public ZhCnProvider(PackOutput output) {
        super(output, ModularThaumaturge.MODID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        addCreativeModeTab(MTCreativeTabs.MODULARTHAUMATURGE.get(), "模块化神秘使");
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            String name = displayName(kind);
            addBlock(MTBlocks.byId(kind.id()), name);
            addItem(MTItems.byId(kind.id()), name);
            add("container.mmcr." + kind.id(), name);
        }
        addBlock(MTBlocks.ADVANCED_ALCHEMICAL_CASING, "高级炼金外壳");
        addItem(MTItems.byId("advanced_alchemical_casing"), "高级炼金外壳");
        addBlock(MTBlocks.ALCHEMICAL_CASING, "炼金外壳");
        addItem(MTItems.byId("alchemical_casing"), "炼金外壳");

        add("requirement.thaumaturge:vis", "灵气");
        add("requirement.thaumaturge:vis.description", "消耗或产生附近区块中的灵气。");
        add("requirement.thaumaturge:flux", "咒波");
        add("requirement.thaumaturge:flux.description", "净化或污染附近区块中的咒波。");
        add("requirement.thaumaturge:essentia", "源质");
        add("requirement.thaumaturge:essentia.description", "与相邻的源质容器交换源质。");

        add("gui.mmcr.controller.failure.modularthaumaturge:missing_vis_hatch", "没有找到灵气仓");
        add("gui.mmcr.controller.failure.modularthaumaturge:missing_flux_hatch", "没有找到咒波仓");
        add("gui.mmcr.controller.failure.modularthaumaturge:missing_essentia_bus", "没有找到源质仓");
        add("gui.mmcr.controller.failure.missing_vis_hatch", "没有找到灵气仓");
        add("gui.mmcr.controller.failure.missing_flux_hatch", "没有找到咒波仓");
        add("gui.mmcr.controller.failure.missing_essentia_bus", "没有找到源质仓");
        add("gui.mmcr.failure.aura_input_missing", "附近区块中的灵气不足");
        add("gui.mmcr.failure.aura_output_blocked", "没有足够的空间输出灵气");
        add("gui.mmcr.failure.essentia_input_missing", "缺少源质输入");
        add("gui.mmcr.failure.essentia_output_blocked", "没有足够的空间用于源质输出");
    }

    private static String displayName(MTHatchKind kind) {
        String tier = tierName(kind);
        String base = baseName(kind.baseId());
        return kind.extended() ? tier + "扩展" + base : tier + base;
    }

    private static String tierName(MTHatchKind kind) {
        if (kind.extended()) {
            return switch (kind.sizeId()) {
                case "basic" -> "基础";
                case "advanced" -> "进阶";
                case "reinforced" -> "强化";
                case "ultimate" -> "究极";
                default -> kind.sizeId();
            };
        }
        return switch (kind.sizeId()) {
            case "tiny" -> "微型";
            case "small" -> "小型";
            case "normal" -> "普通";
            case "reinforced" -> "强化";
            case "big" -> "大型";
            case "huge" -> "巨型";
            case "ludicrous" -> "超级";
            case "vacuum" -> "终极";
            default -> kind.sizeId();
        };
    }

    private static String baseName(String baseId) {
        return switch (baseId) {
            case MTHatchKinds.VIS_INPUT_BASE -> "灵气输入仓";
            case MTHatchKinds.VIS_OUTPUT_BASE -> "灵气输出仓";
            case MTHatchKinds.FLUX_INPUT_BASE -> "咒波输入仓";
            case MTHatchKinds.FLUX_OUTPUT_BASE -> "咒波输出仓";
            case MTHatchKinds.ESSENTIA_INPUT_BASE -> "源质输入仓";
            case MTHatchKinds.ESSENTIA_OUTPUT_BASE -> "源质输出仓";
            default -> throw new IllegalArgumentException("Unknown hatch base: " + baseId);
        };
    }
}
