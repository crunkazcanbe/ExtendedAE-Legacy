package com.github.glodblock.eae.common.parts;

import appeng.api.AEApi;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Upgrades;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.parts.IPartModel;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.parts.automation.PartExportBus;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.util.InventoryAdaptor;
import appeng.util.Platform;
import com.github.glodblock.eae.client.gui.EAEGui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

/** Export bus whose config slots carry an amount (precise / threshold export buses). */
public abstract class PartAmountExportBus extends PartExportBus {

    protected final IActionSource src = new MachineSource(this);

    public PartAmountExportBus(ItemStack is) {
        super(is);
    }

    protected abstract EAEGui gui();

    protected abstract EAEPartModels.Set models();

    /** Export from one config slot; returns how many items moved. */
    protected abstract long exportSlot(InventoryAdaptor dest, IEnergyGrid energy, IMEMonitor<IAEItemStack> inv,
                                       IAEItemStack config, IAEItemStack stored, long budget);

    protected AppEngInternalAEInventory config() {
        return (AppEngInternalAEInventory) this.getInventoryByName("config");
    }

    protected boolean pulse() {
        return this.getInstalledUpgrades(Upgrades.REDSTONE) > 0 && this.getRSMode() == RedstoneMode.SIGNAL_PULSE;
    }

    @Override
    protected TickRateModulation doBusWork() {
        if (!this.getProxy().isActive() || !this.canDoBusWork()) {
            return TickRateModulation.IDLE;
        }
        long budget = this.calculateItemsToSend();
        boolean did = false;
        try {
            InventoryAdaptor dest = this.getHandler();
            if (dest == null) {
                return TickRateModulation.SLEEP;
            }
            IMEMonitor<IAEItemStack> inv = this.getProxy().getStorage().getInventory(AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class));
            IEnergyGrid energy = this.getProxy().getEnergy();
            AppEngInternalAEInventory cfg = this.config();
            for (int x = 0; x < this.availableSlots() && budget > 0; x++) {
                IAEItemStack want = cfg.getAEStackInSlot(x);
                if (want == null || want.getStackSize() <= 0) {
                    continue;
                }
                IAEItemStack stored = inv.getStorageList().findPrecise(want);
                if (stored == null || stored.getStackSize() <= 0) {
                    continue;
                }
                long moved = this.exportSlot(dest, energy, inv, want, stored, budget);
                budget -= moved;
                did |= moved > 0;
            }
        } catch (GridAccessException ignored) {
        }
        return did ? TickRateModulation.FASTER : TickRateModulation.SLOWER;
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            this.gui().open(player, this);
        }
        return true;
    }

    @Override
    public IPartModel getStaticModels() {
        return this.models().get(this.isActive(), this.isPowered());
    }
}
