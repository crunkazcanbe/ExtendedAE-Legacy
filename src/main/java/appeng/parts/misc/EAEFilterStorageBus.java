package appeng.parts.misc;

import appeng.api.AEApi;
import appeng.api.config.AccessRestriction;
import appeng.api.config.IncludeExclude;
import appeng.api.config.Settings;
import appeng.api.config.StorageFilter;
import appeng.api.config.Upgrades;
import appeng.api.networking.storage.IBaseMonitor;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.networking.ticking.ITickManager;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.core.sync.GuiBridge;
import appeng.me.GridAccessException;
import appeng.me.cache.GridStorageCache;
import appeng.me.storage.ITickingMonitor;
import appeng.me.storage.MEInventoryHandler;
import appeng.util.ConfigManager;
import appeng.util.prioritylist.IPartitionList;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/**
 * Base for ExtendedAE storage buses whose filter is not AE2's config grid (mod id, precise
 * amounts...). Lives in AE2's package because PartStorageBus#getInventoryWrapper and
 * #createHandlerHash are package-private; this is AE2's own getInternalHandler with two hooks.
 */
public abstract class EAEFilterStorageBus extends PartStorageBus {

    public EAEFilterStorageBus(ItemStack is) {
        super(is);
    }

    /** The partition list for the handler; null = accept everything. */
    protected abstract IPartitionList<IAEItemStack> createFilter();

    /** Override to wrap the target inventory (e.g. amount-capped insertion). */
    protected MEInventoryHandler<IAEItemStack> createHandler(IMEInventory<IAEItemStack> inv) {
        return new MEInventoryHandler<>(inv, AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class));
    }

    public void refilter() {
        this.resetCache(true);
        this.getHost().markForSave();
    }

    @Override
    public GuiBridge getGuiBridge() {
        // no AE2 GUI to go "back" to from the priority screen; null hides that tab
        return null;
    }

    @Override
    public MEInventoryHandler<IAEItemStack> getInternalHandler() {
        if (this.cached) {
            return this.handler;
        }
        boolean wasSleeping = this.monitor == null;
        this.cached = true;
        TileEntity self = this.getHost().getTile();
        TileEntity target = self.getWorld().getTileEntity(self.getPos().offset(this.getSide().getFacing()));
        int newHandlerHash = this.createHandlerHash(target);
        if (newHandlerHash != 0 && newHandlerHash == this.handlerHash) {
            return this.handler;
        }
        this.handlerHash = newHandlerHash;
        this.handler = null;
        if (this.monitor != null) {
            ((IBaseMonitor) this.monitor).removeListener(this);
        }
        this.monitor = null;
        if (target != null) {
            IMEInventory<IAEItemStack> inv = this.getInventoryWrapper(target);
            if (inv instanceof ITickingMonitor) {
                this.monitor = (ITickingMonitor) inv;
                this.monitor.setActionSource(this.mySrc);
                this.monitor.setMode((StorageFilter) this.getConfigManager().getSetting(Settings.STORAGE_FILTER));
            }
            if (inv != null) {
                this.handler = this.createHandler(inv);
                this.handler.setBaseAccess((AccessRestriction) this.getConfigManager().getSetting(Settings.ACCESS));
                this.handler.setWhitelist(this.getInstalledUpgrades(Upgrades.INVERTER) > 0 ? IncludeExclude.BLACKLIST : IncludeExclude.WHITELIST);
                this.handler.setPriority(this.priority);
                IPartitionList<IAEItemStack> filter = this.createFilter();
                if (filter != null) {
                    this.handler.setPartitionList(filter);
                }
                this.handler.setStorageFilter((StorageFilter) this.getConfigManager().getSetting(Settings.STORAGE_FILTER));
                this.handler.setSticky(this.getInstalledUpgrades(Upgrades.STICKY) > 0);
                if (inv instanceof IBaseMonitor
                        && ((AccessRestriction) ((ConfigManager) this.getConfigManager()).getSetting(Settings.ACCESS)).hasPermission(AccessRestriction.READ)) {
                    ((IBaseMonitor) inv).addListener(this, this.handler);
                }
            }
        }
        if (wasSleeping != (this.monitor == null)) {
            try {
                ITickManager tm = this.getProxy().getTick();
                if (this.monitor == null) {
                    tm.sleepDevice(this.getProxy().getNode());
                } else {
                    tm.wakeDevice(this.getProxy().getNode());
                }
            } catch (GridAccessException ignored) {
            }
        }
        try {
            this.getProxy().getGrid().<GridStorageCache>getCache(IStorageGrid.class).cellUpdate(null);
        } catch (GridAccessException ignored) {
        }
        return this.handler;
    }
}
