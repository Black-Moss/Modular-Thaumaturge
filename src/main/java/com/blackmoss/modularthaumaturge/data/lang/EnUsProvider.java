package com.blackmoss.modularthaumaturge.data.lang;

import com.blackmoss.lazycat.lang.LazyCatLanguageProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.registry.MTBlocks;
import com.blackmoss.modularthaumaturge.registry.MTCreativeTabs;
import com.blackmoss.modularthaumaturge.registry.MTItems;
import net.minecraft.data.PackOutput;

public class EnUsProvider extends LazyCatLanguageProvider {
    public EnUsProvider(PackOutput output) {
        super(output, ModularThaumaturge.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        addCreativeModeTab(MTCreativeTabs.MODULARTHAUMATURGE.get(), "Modular Thaumaturge");
        addBlock(MTBlocks.VIS_INPUT, "Vis Input Hatch");
        addBlock(MTBlocks.VIS_OUTPUT, "Vis Output Hatch");
        addBlock(MTBlocks.FLUX_INPUT, "Flux Input Hatch");
        addBlock(MTBlocks.FLUX_OUTPUT, "Flux Output Hatch");
        addBlock(MTBlocks.ESSENTIA_INPUT, "Essentia Input Bus");
        addBlock(MTBlocks.ESSENTIA_OUTPUT, "Essentia Output Bus");

        addItem(MTItems.VIS_INPUT, "Vis Input Hatch");
        addItem(MTItems.VIS_OUTPUT, "Vis Output Hatch");
        addItem(MTItems.FLUX_INPUT, "Flux Input Hatch");
        addItem(MTItems.FLUX_OUTPUT, "Flux Output Hatch");
        addItem(MTItems.ESSENTIA_INPUT, "Essentia Input Bus");
        addItem(MTItems.ESSENTIA_OUTPUT, "Essentia Output Bus");

        add("container.mmcr.vis_input_hatch", "Vis Input Hatch");
        add("container.mmcr.vis_output_hatch", "Vis Output Hatch");
        add("container.mmcr.flux_input_hatch", "Flux Input Hatch");
        add("container.mmcr.flux_output_hatch", "Flux Output Hatch");
        add("container.mmcr.essentia_input_bus", "Essentia Input Bus");
        add("container.mmcr.essentia_output_bus", "Essentia Output Bus");

        add("requirement.modularthaumaturge:vis", "Vis");
        add("requirement.modularthaumaturge:vis.description", "Consume or produce vis in nearby chunks.");
        add("requirement.modularthaumaturge:flux", "Flux");
        add("requirement.modularthaumaturge:flux.description", "Scrub or pollute flux in nearby chunks.");
        add("requirement.modularthaumaturge:essentia", "Essentia");
        add("requirement.modularthaumaturge:essentia.description", "Transfer essentia with adjacent Thaumaturge storage.");

        add("gui.mmcr.controller.failure.modularthaumaturge:missing_vis_hatch", "No vis hatch found");
        add("gui.mmcr.controller.failure.modularthaumaturge:missing_flux_hatch", "No flux hatch found");
        add("gui.mmcr.controller.failure.modularthaumaturge:missing_essentia_bus", "No essentia bus found");
        add("gui.mmcr.controller.failure.missing_vis_hatch", "No vis hatch found");
        add("gui.mmcr.controller.failure.missing_flux_hatch", "No flux hatch found");
        add("gui.mmcr.controller.failure.missing_essentia_bus", "No essentia bus found");
        add("gui.mmcr.failure.aura_input_missing", "Not enough aura in nearby chunks");
        add("gui.mmcr.failure.aura_output_blocked", "Not enough space for aura output");
        add("gui.mmcr.failure.essentia_input_missing", "Not enough essentia input");
        add("gui.mmcr.failure.essentia_output_blocked", "Not enough space for essentia output");
    }
}
