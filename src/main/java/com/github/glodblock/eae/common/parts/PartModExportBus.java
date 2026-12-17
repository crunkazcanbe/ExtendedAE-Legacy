package com.github.glodblock.eae.common.parts;

import net.minecraft.entity.player.EntityPlayer;
import appeng.util.SettingsFrom;
import appeng.api.storage.data.IAEItemStack;
import appeng.util.prioritylist.IPartitionList;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.github.glodblock.eae.common.me.ModPriorityList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Exports every item of the listed mods. */
public class PartModExportBus extends PartFilterExportBus {

    private String modid = "";

    public PartModExportBus(ItemStack is) {
        super(is);
    }

    @Override
    protected IPartitionList<IAEItemStack> createFilter() {
        return new ModPriorityList(this.modid);
    }

    @Override
    protected EAEGui gui() {
        return EAEGui.MOD_EXPORT_BUS;
    }

    @Override
    protected EAEPartModels.Set models() {
        return EAEPartModels.MOD_EXPORT_BUS;
    }

    @Override
    public String getFilter(int index) {
        return this.modid;
    }

    @Override
    public void setFilter(int index, String value) {
        if (!this.modid.equals(value)) {
            this.modid = value;
            this.refilter();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound extra) {
        super.readFromNBT(extra);
        this.modid = extra.getString("modid");
    }

    @Override
    public void writeToNBT(NBTTagCompound extra) {
        super.writeToNBT(extra);
        extra.setString("modid", this.modid);
    }

    /** Memory card / dismantle: also carry this part's own fields. */
    @Override
    protected NBTTagCompound downloadSettings(SettingsFrom from, NBTTagCompound out) {
        super.downloadSettings(from, out);
        out.setString("modid", this.modid);
        return out;
    }

    @Override
    public void uploadSettings(SettingsFrom from, NBTTagCompound in, EntityPlayer player) {
        super.uploadSettings(from, in, player);
        this.setFilter(0, in.getString("modid"));
    }
}
