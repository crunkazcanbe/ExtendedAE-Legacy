package com.github.glodblock.eae.common.parts;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.parts.IPartModel;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.me.storage.MEInventoryHandler;
import appeng.parts.misc.EAEFilterStorageBus;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.util.Platform;
import appeng.util.prioritylist.IPartitionList;
import appeng.util.prioritylist.PrecisePriorityList;
import com.github.glodblock.eae.client.gui.EAEGui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

/**
 * Storage bus that keeps the attached inventory stocked to exactly the configured amounts:
 * the network only inserts an item while the target holds fewer than its slot's amount.
 * Uses the storage bus's own 63-slot config inventory, amounts included.
 */
public class PartPreciseStorageBus extends EAEFilterStorageBus {

    public PartPreciseStorageBus(ItemStack is) {
        super(is);
    }

    AppEngInternalAEInventory config() {
        return (AppEngInternalAEInventory) this.getInventoryByName("config");
    }

    private IItemList<IAEItemStack> amounts() {
        IItemList<IAEItemStack> list = AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class).createList();
        AppEngInternalAEInventory cfg = this.config();
        for (int x = 0; x < cfg.getSlots(); x++) {
            IAEItemStack is = cfg.getAEStackInSlot(x);
            if (is != null) {
                list.add(is);
            }
        }
        return list;
    }

    @Override
    protected IPartitionList<IAEItemStack> createFilter() {
        return new PrecisePriorityList<>(this.amounts());
    }

    @Override
    protected MEInventoryHandler<IAEItemStack> createHandler(IMEInventory<IAEItemStack> inv) {
        IItemList<IAEItemStack> amounts = this.amounts();
        IItemStorageChannel chan = AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class);
        return new MEInventoryHandler<IAEItemStack>(inv, chan) {
            @Override
            public IAEItemStack injectItems(IAEItemStack input, Actionable type, IActionSource src) {
                if (!this.canAccept(input)) {
                    return input;
                }
                IAEItemStack target = amounts.findPrecise(input);
                long want = target == null ? 0 : target.getStackSize();
                IAEItemStack present = this.getInternal().getAvailableItems(chan.createList()).findPrecise(input);
                want -= present == null ? 0 : present.getStackSize();
                if (want <= 0) {
                    return input;
                }
                if (want >= input.getStackSize()) {
                    return this.getInternal().injectItems(input, type, src);
                }
                IAEItemStack part = input.copy().setStackSize(want);
                IAEItemStack left = this.getInternal().injectItems(part, type, src);
                IAEItemStack rest = input.copy().setStackSize(input.getStackSize() - want + (left == null ? 0 : left.getStackSize()));
                return rest.getStackSize() > 0 ? rest : null;
            }
        };
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            EAEGui.PRECISE_STORAGE_BUS.open(player, this);
        }
        return true;
    }

    @Override
    public IPartModel getStaticModels() {
        return EAEPartModels.PRECISE_STORAGE_BUS.get(this.isActive(), this.isPowered());
    }
}
