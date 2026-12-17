package com.github.glodblock.eae.common.parts;

import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.IAEItemStack;
import appeng.util.InventoryAdaptor;
import com.github.glodblock.eae.client.gui.EAEGui;
import net.minecraft.item.ItemStack;

/**
 * Exports each configured item only in whole batches of the configured amount: either the
 * target takes all N or nothing is sent. With a redstone card on pulse mode, one batch per pulse.
 */
public class PartPreciseExportBus extends PartAmountExportBus {

    public PartPreciseExportBus(ItemStack is) {
        super(is);
    }

    @Override
    protected long exportSlot(InventoryAdaptor dest, IEnergyGrid energy, IMEMonitor<IAEItemStack> inv,
                              IAEItemStack config, IAEItemStack stored, long budget) {
        long batch = config.getStackSize();
        long batches = this.pulse() ? 1 : Math.max(1, budget / batch);
        batches = Math.min(batches, stored.getStackSize() / batch);
        batches = Math.min(batches, ExportHelper.canInsert(dest, stored, batches * batch) / batch);
        if (batches <= 0) {
            return 0;
        }
        return ExportHelper.push(dest, energy, inv, stored, batches * batch, this.src);
    }

    @Override
    protected EAEGui gui() {
        return EAEGui.PRECISE_EXPORT_BUS;
    }

    @Override
    protected EAEPartModels.Set models() {
        return EAEPartModels.PRECISE_EXPORT_BUS;
    }
}
