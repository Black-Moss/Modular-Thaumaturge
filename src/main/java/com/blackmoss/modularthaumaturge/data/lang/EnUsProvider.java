package com.blackmoss.modularthaumaturge.data.lang;

import com.blackmoss.lazycat.lang.LazyCatLanguageProvider;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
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
        for (MTHatchKind kind : MTHatchKinds.ALL) {
            String name = displayName(kind);
            addBlock(MTBlocks.byId(kind.id()), name);
            addItem(MTItems.byId(kind.id()), name);
            add("container.mmcr." + kind.id(), containerName(kind));
        }
        addBlock(MTBlocks.ADVANCED_ALCHEMICAL_CASING, "Advanced Alchemical Casing");
        addItem(MTItems.byId("advanced_alchemical_casing"), "Advanced Alchemical Casing");
        addBlock(MTBlocks.ALCHEMICAL_CASING, "Alchemical Casing");
        addItem(MTItems.byId("alchemical_casing"), "Alchemical Casing");

        add("requirement.thaumaturge:vis", "Vis");
        add("requirement.thaumaturge:vis.description", "Consume or produce vis in nearby chunks.");
        add("requirement.thaumaturge:flux", "Flux");
        add("requirement.thaumaturge:flux.description", "Scrub or pollute flux in nearby chunks.");
        add("requirement.thaumaturge:essentia", "Essentia");
        add("requirement.thaumaturge:essentia.description", "Transfer essentia with adjacent storage.");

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

    private static String displayName(MTHatchKind kind) {
        String tier = tierName(kind);
        String base = baseName(kind.baseId());
        return kind.extended() ? tier + " Extended " + base : tier + " " + base;
    }

    private static String containerName(MTHatchKind kind) {
        String tier = tierShort(kind);
        String base = baseShort(kind.baseId());
        return kind.extended() ? tier + " Ext. " + base : tier + " " + base;
    }

    private static String tierName(MTHatchKind kind) {
        if (kind.extended()) {
            return switch (kind.sizeId()) {
                case "basic" -> "Basic";
                case "advanced" -> "Advanced";
                case "reinforced" -> "Reinforced";
                case "ultimate" -> "Ultimate";
                default -> kind.sizeId();
            };
        }
        return switch (kind.sizeId()) {
            case "tiny" -> "Tiny";
            case "small" -> "Small";
            case "normal" -> "Normal";
            case "reinforced" -> "Reinforced";
            case "big" -> "Big";
            case "huge" -> "Huge";
            case "ludicrous" -> "Ultra";
            case "vacuum" -> "Vacuum";
            default -> kind.sizeId();
        };
    }

    private static String tierShort(MTHatchKind kind) {
        if (kind.extended()) {
            return switch (kind.sizeId()) {
                case "basic" -> "Basic";
                case "advanced" -> "Adv.";
                case "reinforced" -> "Reinf.";
                case "ultimate" -> "Ultimate";
                default -> kind.sizeId();
            };
        }
        return switch (kind.sizeId()) {
            case "tiny" -> "Tiny";
            case "small" -> "Small";
            case "normal" -> "Normal";
            case "reinforced" -> "Reinf.";
            case "big" -> "Big";
            case "huge" -> "Huge";
            case "ludicrous" -> "Ultra";
            case "vacuum" -> "Vacuum";
            default -> kind.sizeId();
        };
    }

    private static String baseName(String baseId) {
        return switch (baseId) {
            case MTHatchKinds.VIS_INPUT_BASE -> "Vis Input Hatch";
            case MTHatchKinds.VIS_OUTPUT_BASE -> "Vis Output Hatch";
            case MTHatchKinds.FLUX_INPUT_BASE -> "Flux Input Hatch";
            case MTHatchKinds.FLUX_OUTPUT_BASE -> "Flux Output Hatch";
            case MTHatchKinds.ESSENTIA_INPUT_BASE -> "Essentia Input Bus";
            case MTHatchKinds.ESSENTIA_OUTPUT_BASE -> "Essentia Output Bus";
            default -> throw new IllegalArgumentException("Unknown hatch base: " + baseId);
        };
    }

    private static String baseShort(String baseId) {
        return switch (baseId) {
            case MTHatchKinds.VIS_INPUT_BASE -> "Vis In";
            case MTHatchKinds.VIS_OUTPUT_BASE -> "Vis Out";
            case MTHatchKinds.FLUX_INPUT_BASE -> "Flux In";
            case MTHatchKinds.FLUX_OUTPUT_BASE -> "Flux Out";
            case MTHatchKinds.ESSENTIA_INPUT_BASE -> "Essentia In Bus";
            case MTHatchKinds.ESSENTIA_OUTPUT_BASE -> "Essentia Out Bus";
            default -> throw new IllegalArgumentException("Unknown hatch base: " + baseId);
        };
    }
}
