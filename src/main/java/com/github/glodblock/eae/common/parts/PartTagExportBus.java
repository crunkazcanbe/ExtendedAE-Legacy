package com.github.glodblock.eae.common.parts;

import net.minecraft.entity.player.EntityPlayer;
import appeng.util.SettingsFrom;
import appeng.api.storage.data.IAEItemStack;
import appeng.util.prioritylist.IPartitionList;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.github.glodblock.eae.common.me.TagPriorityList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Exports every item whose ore-dictionary names match the whitelist and not the blacklist. */
public class PartTagExportBus extends PartFilterExportBus {

    private String white = "";
    private String black = "";

    public PartTagExportBus(ItemStack is) {
        super(is);
    }

    @Override
    protected IPartitionList<IAEItemStack> createFilter() {
        return new TagPriorityList(this.white, this.black);
    }

    @Override
    protected EAEGui gui() {
        return EAEGui.TAG_EXPORT_BUS;
    }

    @Override
    protected EAEPartModels.Set models() {
        return EAEPartModels.TAG_EXPORT_BUS;
    }

    @Override
    public String getFilter(int index) {
        return index == 0 ? this.white : this.black;
    }

    @Override
    public void setFilter(int index, String value) {
        if (!this.getFilter(index).equals(value)) {
            if (index == 0) {
                this.white = value;
            } else {
                this.black = value;
            }
            this.refilter();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound extra) {
        super.readFromNBT(extra);
        this.white = extra.getString("tagWhite");
        this.black = extra.getString("tagBlack");
    }

    @Override
    public void writeToNBT(NBTTagCompound extra) {
        super.writeToNBT(extra);
        extra.setString("tagWhite", this.white);
        extra.setString("tagBlack", this.black);
    }

    /** Memory card / dismantle: also carry this part's own fields. */
    @Override
    protected NBTTagCompound downloadSettings(SettingsFrom from, NBTTagCompound out) {
        super.downloadSettings(from, out);
        out.setString("tagWhite", this.white);
        out.setString("tagBlack", this.black);
        return out;
    }

    @Override
    public void uploadSettings(SettingsFrom from, NBTTagCompound in, EntityPlayer player) {
        super.uploadSettings(from, in, player);
        this.setFilter(0, in.getString("tagWhite"));
        this.setFilter(1, in.getString("tagBlack"));
    }
}
