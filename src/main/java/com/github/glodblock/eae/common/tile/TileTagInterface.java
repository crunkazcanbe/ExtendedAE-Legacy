package com.github.glodblock.eae.common.tile;

import appeng.api.AEApi;
import appeng.api.config.Upgrades;
import appeng.api.implementations.IUpgradeableHost;
import appeng.api.networking.GridFlags;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.IConfigManager;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.tile.grid.AENetworkTile;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.ConfigManager;
import appeng.util.Platform;
import appeng.util.item.AEItemStack;
import com.github.glodblock.eae.common.me.TagPriorityList;
import com.github.glodblock.eae.common.parts.IStringFilterHost;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Tag Inventory ME Interface (ExtendedAE-Plus): shows the network to pipes/hoppers as an item
 * inventory, but only the items whose ore-dictionary names match the whitelist and not the
 * blacklist. Inserting is filtered the same way. 1.12 has no item tags: ore dict stands in.
 */
public class TileTagInterface extends AENetworkTile implements IUpgradeableHost, IStringFilterHost {

    private final IActionSource src = new MachineSource(this);
    private final IConfigManager cm = new ConfigManager((m, s, v) -> { });
    private final IItemHandler noUpgrades = new AppEngInternalInventory(null, 0);
    private final IItemHandler handler = new Handler();
    private String white = "";
    private String black = "";
    private TagPriorityList filter;
    private List<IAEItemStack> view = new ArrayList<>();
    private long viewTime = -1;

    public TileTagInterface() {
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setIdlePowerUsage(1.0);
    }

    private TagPriorityList filter() {
        if (this.filter == null) {
            this.filter = new TagPriorityList(this.white, this.black);
        }
        return this.filter;
    }

    private IMEMonitor<IAEItemStack> inv() throws GridAccessException {
        return this.getProxy().getStorage().getInventory(AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class));
    }

    /** Matching network stacks, rebuilt at most once per tick. */
    private List<IAEItemStack> view() {
        long now = this.world.getTotalWorldTime();
        if (now != this.viewTime) {
            this.viewTime = now;
            this.view = new ArrayList<>();
            if (this.getProxy().isActive()) {
                try {
                    for (IAEItemStack s : this.inv().getStorageList()) {
                        if (s.getStackSize() > 0 && this.filter().isListed(s)) {
                            this.view.add(s.copy());
                        }
                    }
                } catch (GridAccessException ignored) {
                }
            }
        }
        return this.view;
    }

    private class Handler implements IItemHandler {
        @Override
        public int getSlots() {
            return TileTagInterface.this.view().size() + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            List<IAEItemStack> v = TileTagInterface.this.view();
            if (slot >= v.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack s = v.get(slot).createItemStack();
            s.setCount((int) Math.min(s.getMaxStackSize(), v.get(slot).getStackSize()));
            return s;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            TileTagInterface t = TileTagInterface.this;
            IAEItemStack in = AEItemStack.fromItemStack(stack);
            if (in == null || !t.getProxy().isActive() || !t.filter().isListed(in)) {
                return stack;
            }
            try {
                IAEItemStack left = Platform.poweredInsert(t.getProxy().getEnergy(), t.inv(), in, t.src,
                        simulate ? appeng.api.config.Actionable.SIMULATE : appeng.api.config.Actionable.MODULATE);
                t.viewTime = -1;
                return left == null ? ItemStack.EMPTY : left.createItemStack();
            } catch (GridAccessException e) {
                return stack;
            }
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            TileTagInterface t = TileTagInterface.this;
            List<IAEItemStack> v = t.view();
            if (slot >= v.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            IAEItemStack req = v.get(slot).copy();
            req.setStackSize(Math.min(amount, req.getDefinition().getMaxStackSize()));
            try {
                IEnergyGrid e = t.getProxy().getEnergy();
                IAEItemStack got = Platform.poweredExtraction(e, t.inv(), req, t.src,
                        simulate ? appeng.api.config.Actionable.SIMULATE : appeng.api.config.Actionable.MODULATE);
                t.viewTime = -1;
                return got == null ? ItemStack.EMPTY : got.createItemStack();
            } catch (GridAccessException ex) {
                return ItemStack.EMPTY;
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }
    }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing facing) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, facing);
    }

    @Override
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing facing) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(this.handler)
                : super.getCapability(cap, facing);
    }

    @Override
    public AECableType getCableConnectionType(AEPartLocation dir) {
        return AECableType.SMART;
    }

    @Override
    public String getFilter(int index) {
        return index == 0 ? this.white : this.black;
    }

    @Override
    public void setFilter(int index, String value) {
        if (index == 0) {
            this.white = value;
        } else {
            this.black = value;
        }
        this.filter = null;
        this.viewTime = -1;
        this.markDirty();
    }

    @Override
    public int getInstalledUpgrades(Upgrades u) {
        return 0;
    }

    @Override
    public TileEntity getTile() {
        return this;
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.cm;
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        return "upgrades".equals(name) ? this.noUpgrades : null;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.white = data.getString("tagWhite");
        this.black = data.getString("tagBlack");
        this.filter = null;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setString("tagWhite", this.white);
        data.setString("tagBlack", this.black);
        return data;
    }
}
