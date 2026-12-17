package com.github.glodblock.eae.common.parts;

import net.minecraft.entity.player.EntityPlayer;
import appeng.util.SettingsFrom;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.IAEItemStack;
import appeng.util.InventoryAdaptor;
import com.github.glodblock.eae.client.gui.EAEGui;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Exports a configured item only while the network holds more than (GREATER) or at most
 * (LOWER) the configured amount. In GREATER mode it never drains below the threshold.
 */
public class PartThresholdExportBus extends PartAmountExportBus {

    private boolean lowerMode = false;

    public PartThresholdExportBus(ItemStack is) {
        super(is);
    }

    public boolean isLowerMode() {
        return this.lowerMode;
    }

    public void setLowerMode(boolean lower) {
        this.lowerMode = lower;
        this.getHost().markForSave();
    }

    @Override
    protected long exportSlot(InventoryAdaptor dest, IEnergyGrid energy, IMEMonitor<IAEItemStack> inv,
                              IAEItemStack config, IAEItemStack stored, long budget) {
        long thr = config.getStackSize();
        long have = stored.getStackSize();
        long max;
        if (this.lowerMode) {
            if (have > thr) {
                return 0;
            }
            max = budget;
        } else {
            if (have <= thr) {
                return 0;
            }
            max = Math.min(budget, have - thr);
        }
        return ExportHelper.push(dest, energy, inv, stored, max, this.src);
    }

    @Override
    protected EAEGui gui() {
        return EAEGui.THRESHOLD_EXPORT_BUS;
    }

    @Override
    protected EAEPartModels.Set models() {
        return EAEPartModels.THRESHOLD_EXPORT_BUS;
    }

    @Override
    public void readFromNBT(NBTTagCompound extra) {
        super.readFromNBT(extra);
        this.lowerMode = extra.getBoolean("lowerMode");
    }

    @Override
    public void writeToNBT(NBTTagCompound extra) {
        super.writeToNBT(extra);
        extra.setBoolean("lowerMode", this.lowerMode);
    }

    /** Memory card / dismantle: also carry this part's own fields. */
    @Override
    protected NBTTagCompound downloadSettings(SettingsFrom from, NBTTagCompound out) {
        super.downloadSettings(from, out);
        out.setBoolean("lowerMode", this.lowerMode);
        return out;
    }

    @Override
    public void uploadSettings(SettingsFrom from, NBTTagCompound in, EntityPlayer player) {
        super.uploadSettings(from, in, player);
        this.setLowerMode(in.getBoolean("lowerMode"));
    }
}
