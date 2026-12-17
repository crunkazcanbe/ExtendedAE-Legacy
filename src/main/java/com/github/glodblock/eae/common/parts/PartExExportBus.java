package com.github.glodblock.eae.common.parts;

import appeng.parts.automation.PartExportBus;
import net.minecraft.item.ItemStack;

/** Accelerated export bus. See PartExImportBus for why this is the only override needed. */
public class PartExExportBus extends PartExportBus {

    public PartExExportBus(ItemStack is) {
        super(is);
    }

    @Override
    protected int calculateItemsToSend() {
        return super.calculateItemsToSend() * com.github.glodblock.eae.common.EAEConfig.busMultiplier;
    }
}
