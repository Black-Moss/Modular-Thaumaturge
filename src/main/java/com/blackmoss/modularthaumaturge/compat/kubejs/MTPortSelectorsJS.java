package com.blackmoss.modularthaumaturge.compat.kubejs;

import cn.howxu.mmcr.api.machine.BlockPredicate;

@SuppressWarnings("unused")
public interface MTPortSelectorsJS {
    default BlockPredicate anyOfEssentiaInput() {
        return MTPortSelectors.anyOfEssentiaInput();
    }

    default BlockPredicate anyOfEssentiaOutput() {
        return MTPortSelectors.anyOfEssentiaOutput();
    }

    default BlockPredicate anyOfEssentiaPorts() {
        return MTPortSelectors.anyOfEssentiaPorts();
    }

    default BlockPredicate anyEssentiaInput() {
        return anyOfEssentiaInput();
    }

    default BlockPredicate anyEssentiaOutput() {
        return anyOfEssentiaOutput();
    }

    default BlockPredicate anyEssentiaPorts() {
        return anyOfEssentiaPorts();
    }

    default BlockPredicate anyOfVisInput() {
        return MTPortSelectors.anyOfVisInput();
    }

    default BlockPredicate anyOfVisOutput() {
        return MTPortSelectors.anyOfVisOutput();
    }

    default BlockPredicate anyOfVisPorts() {
        return MTPortSelectors.anyOfVisPorts();
    }

    default BlockPredicate anyVisInput() {
        return anyOfVisInput();
    }

    default BlockPredicate anyVisOutput() {
        return anyOfVisOutput();
    }

    default BlockPredicate anyVisPorts() {
        return anyOfVisPorts();
    }

    default BlockPredicate anyOfFluxInput() {
        return MTPortSelectors.anyOfFluxInput();
    }

    default BlockPredicate anyOfFluxOutput() {
        return MTPortSelectors.anyOfFluxOutput();
    }

    default BlockPredicate anyOfFluxPorts() {
        return MTPortSelectors.anyOfFluxPorts();
    }

    default BlockPredicate anyFluxInput() {
        return anyOfFluxInput();
    }

    default BlockPredicate anyFluxOutput() {
        return anyOfFluxOutput();
    }

    default BlockPredicate anyFluxPorts() {
        return anyOfFluxPorts();
    }
}
