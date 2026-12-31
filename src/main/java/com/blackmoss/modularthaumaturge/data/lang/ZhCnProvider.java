package com.blackmoss.modularthaumaturge.data.lang;

import com.blackmoss.lazycat.lang.LazyCatLanguageProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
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
        addBlock(MTBlocks.VIS_INPUT, "魔力输入仓");
        addBlock(MTBlocks.VIS_OUTPUT, "魔力输出仓");
        addBlock(MTBlocks.FLUX_INPUT, "咒波输入仓");
        addBlock(MTBlocks.FLUX_OUTPUT, "咒波输出仓");
        addBlock(MTBlocks.ESSENTIA_INPUT, "源质输入仓");
        addBlock(MTBlocks.ESSENTIA_OUTPUT, "源质输出仓");

        addItem(MTItems.VIS_INPUT, "魔力输入仓");
        addItem(MTItems.VIS_OUTPUT, "魔力输出仓");
        addItem(MTItems.FLUX_INPUT, "咒波输入仓");
        addItem(MTItems.FLUX_OUTPUT, "咒波输出仓");
        addItem(MTItems.ESSENTIA_INPUT, "源质输入仓");
        addItem(MTItems.ESSENTIA_OUTPUT, "源质输出仓");

        add("container.mmcr.vis_input_hatch", "魔力输入仓");
        add("container.mmcr.vis_output_hatch", "魔力输出仓");
        add("container.mmcr.flux_input_hatch", "咒波输入仓");
        add("container.mmcr.flux_output_hatch", "咒波输出仓");
        add("container.mmcr.essentia_input_bus", "源质输入仓");
        add("container.mmcr.essentia_output_bus", "源质输出仓");

        add("requirement.modularthaumaturge:vis", "魔力");
        add("requirement.modularthaumaturge:vis.description", "消耗或产生附近区块中的魔力。");
        add("requirement.modularthaumaturge:flux", "咒波");
        add("requirement.modularthaumaturge:flux.description", "净化或污染附近区块中的咒波。");
        add("requirement.modularthaumaturge:essentia", "源质");
        add("requirement.modularthaumaturge:essentia.description", "与相邻的神秘时代源质容器交换源质。");

        add("gui.mmcr.controller.failure.modularthaumaturge:missing_vis_hatch", "没有找到魔力仓");
        add("gui.mmcr.controller.failure.modularthaumaturge:missing_flux_hatch", "没有找到咒波仓");
        add("gui.mmcr.controller.failure.modularthaumaturge:missing_essentia_bus", "没有找到源质仓");
        add("gui.mmcr.controller.failure.missing_vis_hatch", "没有找到魔力仓");
        add("gui.mmcr.controller.failure.missing_flux_hatch", "没有找到咒波仓");
        add("gui.mmcr.controller.failure.missing_essentia_bus", "没有找到源质仓");
        add("gui.mmcr.failure.aura_input_missing", "附近区块中的灵气不足");
        add("gui.mmcr.failure.aura_output_blocked", "没有足够的空间输出灵气");
        add("gui.mmcr.failure.essentia_input_missing", "缺少源质输入");
        add("gui.mmcr.failure.essentia_output_blocked", "没有足够的空间用于源质输出");
    }
}
