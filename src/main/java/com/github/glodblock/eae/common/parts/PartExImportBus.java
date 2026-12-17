package com.github.glodblock.eae.common.parts;

import appeng.parts.automation.PartImportBus;
import net.minecraft.item.ItemStack;

/**
 * Accelerated import bus — moves EAEConfig.busMultiplier times as much per operation
 * as a normal import bus at the same speed-card level.
 *
 * All the real work stays in AE2's PartImportBus; the only thing that changes is how
 * many items one bus operation is allowed to move. calculateItemsToSend() is the single
 * place AE2 decides that (PartSharedItemBus), so overriding it here scales the whole
 * bus without touching AE2's inventory, network or ticking logic.
 */
public class PartExImportBus extends PartImportBus {

    public PartExImportBus(ItemStack is) {
        super(is);
    }

    @Override
    protected int calculateItemsToSend() {
        return super.calculateItemsToSend() * com.github.glodblock.eae.common.EAEConfig.busMultiplier;
    }
}
