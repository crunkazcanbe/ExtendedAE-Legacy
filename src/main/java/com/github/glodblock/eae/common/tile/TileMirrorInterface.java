package com.github.glodblock.eae.common.tile;

import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.util.AEPartLocation;
import appeng.helpers.DualityInterface;
import appeng.helpers.IInterfaceHost;
import appeng.tile.misc.TileInterface;
import appeng.util.SettingsFrom;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.List;

/**
 * Mirror Pattern Interface (ExtendedAE-Plus "Mirror Pattern Provider", 1.12: the interface is the
 * pattern provider): copies the patterns, upgrade cards and settings of a bound master interface
 * every second, so the same recipes run in parallel elsewhere. The copies never drop and the
 * block has no GUI, so they can't be taken out. Hidden from the interface terminal.
 */
public class TileMirrorInterface extends TileInterface implements ITickable {

    private BlockPos master;
    private int masterDim;
    private int masterSide = -1;
    private int ticks;

    public boolean isBound() {
        return this.master != null;
    }

    public BlockPos getMaster() {
        return this.master;
    }

    public int patternCount() {
        int n = 0;
        IItemHandler p = this.getInterfaceDuality().getPatterns();
        for (int i = 0; i < p.getSlots(); i++) {
            n += p.getStackInSlot(i).isEmpty() ? 0 : 1;
        }
        return n;
    }

    public void bind(BlockPos pos, int dim, int side) {
        this.master = pos;
        this.masterDim = dim;
        this.masterSide = side;
        this.ticks = 19;
        this.markDirty();
    }

    public void unbind() {
        this.master = null;
        this.copy(null);
        this.markDirty();
    }

    /** The interface (block or cable part) at a position, never a mirror. */
    public static DualityInterface interfaceAt(World w, BlockPos pos, int side) {
        if (w == null || !w.isBlockLoaded(pos)) {
            return null;
        }
        TileEntity te = w.getTileEntity(pos);
        if (te instanceof TileMirrorInterface) {
            return null;
        }
        if (te instanceof IInterfaceHost) {
            return ((IInterfaceHost) te).getInterfaceDuality();
        }
        if (te instanceof IPartHost && side >= 0) {
            IPart p = ((IPartHost) te).getPart(AEPartLocation.fromOrdinal(side));
            return p instanceof IInterfaceHost ? ((IInterfaceHost) p).getInterfaceDuality() : null;
        }
        return null;
    }

    @Override
    public void update() {
        if (this.world.isRemote || ++this.ticks % 20 != 0) {
            return;
        }
        DualityInterface d = this.getInterfaceDuality();
        if (d.getConfigManager().getSetting(Settings.INTERFACE_TERMINAL) != YesNo.NO) {
            d.getConfigManager().putSetting(Settings.INTERFACE_TERMINAL, YesNo.NO);
        }
        if (this.master == null) {
            return;
        }
        WorldServer w = DimensionManager.getWorld(this.masterDim);
        DualityInterface m = interfaceAt(w, this.master, this.masterSide);
        if (m != null) {
            this.copy(m);
        }
    }

    /** Make our patterns/upgrades/settings equal the master's (null = clear). */
    private void copy(DualityInterface m) {
        DualityInterface d = this.getInterfaceDuality();
        if (m != null) {
            NBTTagCompound cfg = new NBTTagCompound();
            m.getConfigManager().writeToNBT(cfg);
            d.getConfigManager().readFromNBT(cfg);
            d.getConfigManager().putSetting(Settings.INTERFACE_TERMINAL, YesNo.NO);
        }
        sync(m == null ? null : m.getInventoryByName("upgrades"), d.getInventoryByName("upgrades"));
        sync(m == null ? null : m.getPatterns(), d.getPatterns());
    }

    private static void sync(IItemHandler from, IItemHandler to) {
        for (int i = 0; i < to.getSlots(); i++) {
            ItemStack want = from != null && i < from.getSlots() ? from.getStackInSlot(i) : ItemStack.EMPTY;
            if (!ItemStack.areItemStacksEqual(want, to.getStackInSlot(i))) {
                ((IItemHandlerModifiable) to).setStackInSlot(i, want.copy());
            }
        }
    }

    /** Settings come from the master only (AE2's upload would turn our copies into blank patterns). */
    @Override
    public void uploadSettings(SettingsFrom from, NBTTagCompound compound, EntityPlayer player) {
    }

    @Override
    public void getDrops(World w, BlockPos pos, List<ItemStack> drops) {
        this.unbind();
        super.getDrops(w, pos, drops);
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.master = data.hasKey("mirrorMaster") ? BlockPos.fromLong(data.getLong("mirrorMaster")) : null;
        this.masterDim = data.getInteger("mirrorDim");
        this.masterSide = data.hasKey("mirrorSide") ? data.getInteger("mirrorSide") : -1;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        if (this.master != null) {
            data.setLong("mirrorMaster", this.master.toLong());
            data.setInteger("mirrorDim", this.masterDim);
            data.setInteger("mirrorSide", this.masterSide);
        }
        return data;
    }
}
