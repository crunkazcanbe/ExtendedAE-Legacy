package com.github.glodblock.eae.common.parts;

import appeng.util.SettingsFrom;
import appeng.api.parts.IPartModel;
import appeng.api.storage.data.IAEItemStack;
import appeng.parts.misc.EAEFilterStorageBus;
import appeng.util.Platform;
import appeng.util.prioritylist.IPartitionList;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.github.glodblock.eae.common.me.ModPriorityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

/** Storage bus that only lets items of the listed mods through. */
public class PartModStorageBus extends EAEFilterStorageBus implements IStringFilterHost {

    private String modid = "";

    public PartModStorageBus(ItemStack is) {
        super(is);
    }

    @Override
    protected IPartitionList<IAEItemStack> createFilter() {
        return new ModPriorityList(this.modid);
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
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.modid = data.getString("modid");
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setString("modid", this.modid);
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            EAEGui.MOD_STORAGE_BUS.open(player, this);
        }
        return true;
    }

    @Override
    public IPartModel getStaticModels() {
        return EAEPartModels.MOD_STORAGE_BUS.get(this.isActive(), this.isPowered());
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
