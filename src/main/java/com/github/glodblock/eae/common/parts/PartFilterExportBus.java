package com.github.glodblock.eae.common.parts;

import appeng.api.AEApi;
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
import appeng.util.InventoryAdaptor;
import appeng.util.Platform;
import appeng.util.prioritylist.IPartitionList;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.google.common.collect.ImmutableList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

/**
 * Export bus that exports whatever in the network matches a text filter instead of its config
 * slots (ExtendedAE's PartSpecialExportBus). Subclasses give the filter, GUI and model.
 */
public abstract class PartFilterExportBus extends PartExportBus implements IStringFilterHost {

    protected final IActionSource src = new MachineSource(this);
    protected IPartitionList<IAEItemStack> filter;

    public PartFilterExportBus(ItemStack is) {
        super(is);
    }

    protected abstract IPartitionList<IAEItemStack> createFilter();

    protected abstract EAEGui gui();

    protected abstract EAEPartModels.Set models();

    protected void refilter() {
        this.filter = null;
        this.getHost().markForSave();
    }

    @Override
    protected TickRateModulation doBusWork() {
        if (!this.getProxy().isActive() || !this.canDoBusWork()) {
            return TickRateModulation.IDLE;
        }
        if (this.filter == null) {
            this.filter = this.createFilter();
        }
        if (this.filter.isEmpty()) {
            return TickRateModulation.SLOWER;
        }
        long toSend = this.calculateItemsToSend();
        boolean did = false;
        try {
            InventoryAdaptor dest = this.getHandler();
            if (dest == null) {
                return TickRateModulation.SLEEP;
            }
            IMEMonitor<IAEItemStack> inv = this.getProxy().getStorage().getInventory(AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class));
            IEnergyGrid energy = this.getProxy().getEnergy();
            for (IAEItemStack st : ImmutableList.copyOf(inv.getStorageList())) {
                if (toSend <= 0) {
                    break;
                }
                if (st.getStackSize() > 0 && this.filter.isListed(st)) {
                    long moved = ExportHelper.push(dest, energy, inv, st, toSend, this.src);
                    toSend -= moved;
                    did |= moved > 0;
                }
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
