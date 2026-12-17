package com.github.glodblock.eae.common.parts;

import appeng.api.config.Actionable;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.data.IAEItemStack;
import appeng.util.InventoryAdaptor;
import appeng.util.Platform;
import com.google.common.primitives.Ints;
import net.minecraft.item.ItemStack;

/** AE2's PartExportBus#pushItemIntoTarget (private there), returning how many items moved. */
public final class ExportHelper {

    private ExportHelper() {
    }

    /** How many of {@code what} (up to {@code max}) the target would take right now. */
    public static long canInsert(InventoryAdaptor d, IAEItemStack what, long max) {
        ItemStack in = what.createItemStack();
        in.setCount(Ints.saturatedCast(max));
        ItemStack rest = d.simulateAdd(in);
        return max - (rest.isEmpty() ? 0 : rest.getCount());
    }

    public static long push(InventoryAdaptor d, IEnergyGrid energy, IMEInventory<IAEItemStack> inv,
                            IAEItemStack stored, long max, IActionSource src) {
        long canFit = Math.min(Math.min(max, stored.getStackSize()), canInsert(d, stored, Math.min(max, stored.getStackSize())));
        if (canFit <= 0) {
            return 0;
        }
        IAEItemStack req = stored.copy();
        req.setStackSize(canFit);
        IAEItemStack got = Platform.poweredExtraction(energy, inv, req, src);
        if (got == null || got.getStackSize() <= 0) {
            return 0;
        }
        ItemStack in = got.createItemStack();
        in.setCount(Ints.saturatedCast(got.getStackSize()));
        ItemStack failed = d.addItems(in);
        long moved = got.getStackSize();
        if (!failed.isEmpty()) {
            IAEItemStack back = got.copy();
            back.setStackSize(failed.getCount());
            inv.injectItems(back, Actionable.MODULATE, src);
            moved -= failed.getCount();
        }
        return moved;
    }
}
