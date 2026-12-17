package com.github.glodblock.eae.common.parts;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.config.YesNo;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartModel;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.IStorageChannel;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.core.settings.TickRates;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.parts.automation.PartFormationPlane;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.util.Platform;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.google.common.collect.ImmutableList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Formation plane that pulls its configured items out of the network and places/drops them
 * on its own, like an export bus into the world. It is NOT a storage target, so the network
 * never pushes into it. Speed cards drop bigger stacks (1/8/32/64/96 like ExtendedAE).
 */
public class PartActiveFormationPlane extends PartFormationPlane implements IGridTickable {

    private static final long[] DROP = {1, 8, 32, 64, 96};
    private final IActionSource src = new MachineSource(this);

    public PartActiveFormationPlane(ItemStack is) {
        super(is);
    }

    @Override
    public List<IMEInventoryHandler> getCellArray(IStorageChannel channel) {
        return Collections.emptyList();
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(TickRates.ExportBus.getMin(), TickRates.ExportBus.getMax(), false, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!this.getProxy().isActive()) {
            return TickRateModulation.IDLE;
        }
        try {
            IMEMonitor<IAEItemStack> inv = this.getProxy().getStorage().getInventory(AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class));
            IEnergyGrid energy = this.getProxy().getEnergy();
            for (IAEItemStack what : this.candidates(inv)) {
                if (this.place(what, inv, energy)) {
                    return TickRateModulation.FASTER;
                }
            }
        } catch (GridAccessException ignored) {
        }
        return TickRateModulation.SLOWER;
    }

    /** Network stacks to try: the config slots (fuzzy-expanded) or, with an inverter, everything not listed. */
    private Collection<IAEItemStack> candidates(IMEMonitor<IAEItemStack> inv) {
        AppEngInternalAEInventory cfg = (AppEngInternalAEInventory) this.getInventoryByName("config");
        int slots = Math.min(cfg.getSlots(), 18 + 9 * this.getInstalledUpgrades(Upgrades.CAPACITY));
        boolean fuzzy = this.getInstalledUpgrades(Upgrades.FUZZY) > 0;
        FuzzyMode fm = (FuzzyMode) this.getConfigManager().getSetting(Settings.FUZZY_MODE);
        List<IAEItemStack> listed = new ArrayList<>();
        List<IAEItemStack> out = new ArrayList<>();
        for (int x = 0; x < slots; x++) {
            IAEItemStack c = cfg.getAEStackInSlot(x);
            if (c == null) {
                continue;
            }
            listed.add(c);
            if (fuzzy) {
                out.addAll(inv.getStorageList().findFuzzy(c, fm));
            } else {
                IAEItemStack s = inv.getStorageList().findPrecise(c);
                if (s != null) {
                    out.add(s);
                }
            }
        }
        if (this.getInstalledUpgrades(Upgrades.INVERTER) == 0) {
            return out;
        }
        List<IAEItemStack> rest = new ArrayList<>();
        for (IAEItemStack s : ImmutableList.copyOf(inv.getStorageList())) {
            boolean hit = false;
            for (IAEItemStack c : listed) {
                hit |= fuzzy ? s.fuzzyComparison(c, fm) : s.equals(c);
            }
            if (!hit) {
                rest.add(s);
            }
        }
        return rest;
    }

    private boolean place(IAEItemStack what, IMEMonitor<IAEItemStack> inv, IEnergyGrid energy) {
        if (what == null || what.getStackSize() <= 0) {
            return false;
        }
        boolean blocks = this.getConfigManager().getSetting(Settings.PLACE_BLOCK) == YesNo.YES;
        long want = blocks ? 1 : DROP[Math.min(4, this.getInstalledUpgrades(Upgrades.SPEED))];
        IAEItemStack req = what.copy().setStackSize(Math.min(want, what.getStackSize()));
        IAEItemStack sim = this.injectItems(req.copy(), Actionable.SIMULATE, this.src);
        long fits = req.getStackSize() - (sim == null ? 0 : sim.getStackSize());
        if (fits <= 0) {
            return false;
        }
        IAEItemStack got = Platform.poweredExtraction(energy, inv, req.setStackSize(fits), this.src);
        if (got == null || got.getStackSize() <= 0) {
            return false;
        }
        long had = got.getStackSize();
        IAEItemStack left = this.injectItems(got, Actionable.MODULATE, this.src);
        if (left != null && left.getStackSize() > 0) {
            Platform.poweredInsert(energy, inv, left, this.src);
        }
        return left == null || left.getStackSize() < had;
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            EAEGui.ACTIVE_FORMATION_PLANE.open(player, this);
        }
        return true;
    }

    @Override
    public ItemStack getItemStackRepresentation() {
        return this.getItemStack().copy();
    }

    @Override
    public IPartModel getStaticModels() {
        return EAEPartModels.ACTIVE_FORMATION_PLANE.get(this.getConnections(), this.isPowered(), this.isActive());
    }
}
