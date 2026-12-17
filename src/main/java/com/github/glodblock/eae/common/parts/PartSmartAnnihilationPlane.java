package com.github.glodblock.eae.common.parts;

import appeng.api.AEApi;
import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.parts.IPartModel;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.api.util.IConfigManager;
import appeng.parts.automation.PartAnnihilationPlane;
import appeng.parts.automation.StackUpgradeInventory;
import appeng.parts.automation.UpgradeInventory;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.util.ConfigManager;
import appeng.util.IConfigManagerHost;
import appeng.util.Platform;
import appeng.util.inv.IAEAppEngInventory;
import appeng.util.inv.InvOperation;
import appeng.util.item.AEItemStack;
import appeng.util.prioritylist.FuzzyPriorityList;
import appeng.util.prioritylist.IPartitionList;
import appeng.util.prioritylist.PrecisePriorityList;
import com.github.glodblock.eae.client.gui.EAEGui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import net.minecraftforge.items.IItemHandler;

import java.util.List;

/**
 * Annihilation plane with a 63-slot filter: it only breaks blocks whose drops all pass the
 * filter and only picks up item entities that pass it (fuzzy / inverter / capacity cards).
 * AE2 keeps the break logic private, so a refused block is made "too expensive" instead.
 */
public class PartSmartAnnihilationPlane extends PartAnnihilationPlane implements IAEAppEngInventory, IConfigManagerHost {

    private final AppEngInternalAEInventory config = new AppEngInternalAEInventory(this, 63);
    private final UpgradeInventory upgrades = new StackUpgradeInventory(this.getItemStack(), this, 5);
    private final IConfigManager cm = new ConfigManager(this);
    private IPartitionList<IAEItemStack> filter;

    public PartSmartAnnihilationPlane(ItemStack is) {
        super(is);
        this.cm.registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    }

    private boolean passes(ItemStack s) {
        if (s.isEmpty()) {
            return false;
        }
        if (this.filter == null) {
            IItemList<IAEItemStack> list = AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class).createList();
            int slots = Math.min(63, 18 + 9 * this.getInstalledUpgrades(Upgrades.CAPACITY));
            for (int x = 0; x < slots; x++) {
                IAEItemStack c = this.config.getAEStackInSlot(x);
                if (c != null) {
                    list.add(c);
                }
            }
            this.filter = this.getInstalledUpgrades(Upgrades.FUZZY) > 0
                    ? new FuzzyPriorityList<>(list, (FuzzyMode) this.cm.getSetting(Settings.FUZZY_MODE))
                    : new PrecisePriorityList<>(list);
        }
        boolean listed = this.filter.isListed(AEItemStack.fromItemStack(s));
        return this.getInstalledUpgrades(Upgrades.INVERTER) > 0 ? !listed : listed;
    }

    @Override
    protected float calculateEnergyUsage(WorldServer w, BlockPos pos, List<ItemStack> items) {
        boolean ok = !items.isEmpty() || this.getInstalledUpgrades(Upgrades.INVERTER) > 0;
        for (ItemStack s : items) {
            ok &= this.passes(s);
        }
        // AE2 skips the block when the network can't pay; that is the only hook it leaves open
        return ok ? super.calculateEnergyUsage(w, pos, items) : Float.MAX_VALUE;
    }

    @Override
    public void onEntityCollision(Entity entity) {
        if (entity instanceof EntityItem && !this.passes(((EntityItem) entity).getItem())) {
            return;
        }
        super.onEntityCollision(entity);
    }

    @Override
    public int getInstalledUpgrades(Upgrades u) {
        return this.upgrades.getInstalledUpgrades(u);
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.cm;
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        return "config".equals(name) ? this.config : "upgrades".equals(name) ? this.upgrades : null;
    }

    @Override
    public void updateSetting(IConfigManager manager, Enum settingName, Enum newValue) {
        this.filter = null;
        this.getHost().markForSave();
    }

    @Override
    public void saveChanges() {
        this.getHost().markForSave();
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        this.filter = null;
        this.getHost().markForSave();
        try {
            this.getProxy().getTick().alertDevice(this.getProxy().getNode());
        } catch (Exception ignored) {
        }
    }

    @Override
    public void getDrops(List<ItemStack> drops, boolean wrenched) {
        for (ItemStack s : this.upgrades) {
            if (!s.isEmpty()) {
                drops.add(s);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.config.readFromNBT(data, "config");
        this.upgrades.readFromNBT(data, "upgrades");
        this.cm.readFromNBT(data);
        this.filter = null;
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        this.config.writeToNBT(data, "config");
        this.upgrades.writeToNBT(data, "upgrades");
        this.cm.writeToNBT(data);
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            EAEGui.SMART_ANNIHILATION_PLANE.open(player, this);
        }
        return true;
    }

    @Override
    public IPartModel getStaticModels() {
        return EAEPartModels.SMART_ANNIHILATION_PLANE.get(this.getConnections(), this.isPowered(), this.isActive());
    }
}
