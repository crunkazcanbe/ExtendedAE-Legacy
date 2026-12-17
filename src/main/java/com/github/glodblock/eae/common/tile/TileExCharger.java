package com.github.glodblock.eae.common.tile;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.PowerUnits;
import appeng.api.definitions.IMaterials;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.implementations.tiles.ICrankable;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.DimensionalCoord;
import appeng.core.AEConfig;
import appeng.core.features.AEFeature;
import appeng.core.settings.TickRates;
import appeng.me.GridAccessException;
import appeng.tile.grid.AENetworkPowerTile;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.Platform;
import appeng.util.inv.InvOperation;
import appeng.util.inv.filter.IAEItemFilter;
import appeng.util.item.AEItemStack;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Same behaviour as AE2's charger, but works on four stacks at once.
 */
public class TileExCharger extends AENetworkPowerTile implements ICrankable, IGridTickable {

    public static final int SLOTS = 4;

    private static final int POWER_PER_SLOT = 1600;
    private static final int POWER_MAXIMUM_AMOUNT = POWER_PER_SLOT * SLOTS;
    private static final int POWER_THRESHOLD = POWER_PER_SLOT - 1;
    private static final int POWER_PER_CRANK_TURN = 160;

    private final AppEngInternalInventory inv = new AppEngInternalInventory(this, SLOTS, 1, new ChargerInvFilter());

    public TileExCharger() {
        this.getProxy().setValidSides(EnumSet.noneOf(EnumFacing.class));
        this.getProxy().setFlags();
        this.setInternalMaxPower(POWER_MAXIMUM_AMOUNT);
        this.getProxy().setIdlePowerUsage(0);
    }

    @Override
    public @NotNull AECableType getCableConnectionType(@NotNull AEPartLocation dir) {
        return AECableType.COVERED;
    }

    @Override
    protected boolean readFromStream(ByteBuf data) throws IOException {
        boolean c = super.readFromStream(data);
        for (int slot = 0; slot < SLOTS; slot++) {
            try {
                IAEItemStack item = AEItemStack.fromPacket(data);
                this.inv.setStackInSlot(slot, item.createItemStack());
            } catch (Throwable t) {
                this.inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        return c;
    }

    @Override
    protected void writeToStream(ByteBuf data) throws IOException {
        super.writeToStream(data);
        for (int slot = 0; slot < SLOTS; slot++) {
            AEItemStack is = AEItemStack.fromItemStack(this.inv.getStackInSlot(slot));
            if (is != null) {
                is.writeToPacket(data);
            }
        }
    }

    @Override
    public void setOrientation(EnumFacing inForward, EnumFacing inUp) {
        super.setOrientation(inForward, inUp);
        this.getProxy().setValidSides(EnumSet.of(this.getUp(), this.getUp().getOpposite()));
        this.setPowerSides(EnumSet.of(this.getUp(), this.getUp().getOpposite()));
    }

    @Override
    public boolean requiresTESR() {
        return true;
    }

    @Override
    public boolean canTurn() {
        return this.getInternalCurrentPower() < this.getInternalMaxPower();
    }

    @Override
    public void applyTurn() {
        this.injectExternalPower(PowerUnits.AE, POWER_PER_CRANK_TURN, Actionable.MODULATE);
        // crank only ever finishes one crystal per turn, same as vanilla AE2
        for (int slot = 0; slot < SLOTS; slot++) {
            if (this.getInternalCurrentPower() > POWER_THRESHOLD && this.chargeCrystal(slot)) {
                break;
            }
        }
    }

    @Override
    public boolean canCrankAttach(EnumFacing directionToCrank) {
        return this.getUp() == directionToCrank || this.getUp().getOpposite() == directionToCrank;
    }

    @Override
    public @NotNull IItemHandler getInternalInventory() {
        return this.inv;
    }

    @Override
    public void onChangeInventory(@NotNull IItemHandler inv, int slot, @NotNull InvOperation mc, @NotNull ItemStack removed, @NotNull ItemStack added) {
        try {
            this.getProxy().getTick().wakeDevice(this.getProxy().getNode());
        } catch (GridAccessException ignored) {
        }
        this.markForUpdate();
    }

    /**
     * Right click: fill the first empty slot from the held stack, or if the player isn't holding
     * anything chargeable, pop everything back out.
     */
    public void activate(EntityPlayer player) {
        if (!Platform.hasPermissions(new DimensionalCoord(this), player)) {
            return;
        }
        ItemStack held = player.inventory.getCurrentItem();
        if (!held.isEmpty() && AEConfig.instance().isFeatureEnabled(AEFeature.CERTUS) && this.isValidInput(held)) {
            for (int slot = 0; slot < SLOTS; slot++) {
                if (this.inv.getStackInSlot(slot).isEmpty()) {
                    this.inv.setStackInSlot(slot, player.inventory.decrStackSize(player.inventory.currentItem, 1));
                    return;
                }
            }
        }
        List<ItemStack> drops = new ArrayList<>();
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = this.inv.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                drops.add(stack);
                this.inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        if (!drops.isEmpty()) {
            Platform.spawnDrops(this.world, this.pos.offset(this.getForward()), drops);
        }
    }

    @Override
    public @NotNull TickingRequest getTickingRequest(@NotNull IGridNode node) {
        return new TickingRequest(TickRates.Charger.getMin(), TickRates.Charger.getMin(), false, true);
    }

    @Override
    public @NotNull TickRateModulation tickingRequest(@NotNull IGridNode node, int ticksSinceLastCall) {
        this.doWork();
        return TickRateModulation.FASTER;
    }

    private void doWork() {
        boolean changed = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = this.inv.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (Platform.isChargeable(stack)) {
                changed |= this.chargeItem(slot, stack);
            } else if (this.getInternalCurrentPower() > POWER_THRESHOLD
                    && this.isCertusCrystal(stack)
                    && Platform.getRandomFloat() > 0.8f) {
                changed |= this.chargeCrystal(slot);
            }
        }

        if (this.getInternalCurrentPower() < this.getInternalMaxPower() - 1) {
            try {
                double toExtract = Math.min(POWER_PER_SLOT * SLOTS / 2.0, this.getInternalMaxPower() - this.getInternalCurrentPower());
                double extracted = this.getProxy().getEnergy().extractAEPower(toExtract, Actionable.MODULATE, PowerMultiplier.ONE);
                this.injectExternalPower(PowerUnits.AE, extracted, Actionable.MODULATE);
            } catch (GridAccessException ignored) {
            }
            changed = true;
        }

        if (changed) {
            this.markForUpdate();
        }
    }

    private boolean chargeItem(int slot, ItemStack stack) {
        IAEItemPowerStorage ps = (IAEItemPowerStorage) stack.getItem();
        double missingAEPower = ps.getAEMaxPower(stack) - ps.getAECurrentPower(stack);
        if (missingAEPower <= 0) {
            return false;
        }
        double chargeRate = AEApi.instance().registries().charger().getChargeRate(stack.getItem());
        double extractedAmount = this.extractAEPower(chargeRate, Actionable.MODULATE, PowerMultiplier.CONFIG);
        double toExtract = Math.min(chargeRate - extractedAmount, missingAEPower);
        try {
            extractedAmount += this.getProxy().getEnergy().extractAEPower(toExtract, Actionable.MODULATE, PowerMultiplier.ONE);
        } catch (GridAccessException ignored) {
        }
        if (extractedAmount <= 0) {
            return false;
        }
        double adjustment = ps.injectAEPower(stack, extractedAmount, Actionable.MODULATE);
        this.setInternalCurrentPower(this.getInternalCurrentPower() + adjustment);
        this.inv.setStackInSlot(slot, stack);
        return true;
    }

    /**
     * Turns one slot of certus quartz into charged certus quartz, if it holds any and we can pay for it.
     */
    private boolean chargeCrystal(int slot) {
        ItemStack stack = this.inv.getStackInSlot(slot);
        if (stack.isEmpty() || !this.isCertusCrystal(stack)) {
            return false;
        }
        IMaterials materials = AEApi.instance().definitions().materials();
        this.extractAEPower(POWER_PER_SLOT, Actionable.MODULATE, PowerMultiplier.CONFIG);
        materials.certusQuartzCrystalCharged().maybeStack(stack.getCount())
                .ifPresent(charged -> this.inv.setStackInSlot(slot, charged));
        return true;
    }

    private boolean isCertusCrystal(ItemStack stack) {
        IMaterials materials = AEApi.instance().definitions().materials();
        if (materials.certusQuartzCrystal().isSameAs(stack)) {
            return true;
        }
        ItemStack certus = materials.certusQuartzCrystal().maybeStack(1).orElse(ItemStack.EMPTY);
        return AEItemStack.fromItemStack(stack).sameOre(AEItemStack.fromItemStack(certus));
    }

    private boolean isValidInput(ItemStack stack) {
        return Platform.isChargeable(stack) || this.isCertusCrystal(stack);
    }

    private class ChargerInvFilter implements IAEItemFilter {

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            return TileExCharger.this.isValidInput(stack);
        }

        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (Platform.isChargeable(stack)) {
                IAEItemPowerStorage ips = (IAEItemPowerStorage) stack.getItem();
                return ips.getAECurrentPower(stack) >= ips.getAEMaxPower(stack);
            }
            return AEApi.instance().definitions().materials().certusQuartzCrystalCharged().isSameAs(stack);
        }
    }
}
