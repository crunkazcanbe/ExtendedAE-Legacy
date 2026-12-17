package com.github.glodblock.eae.common.parts;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartModel;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.me.GridAccessException;
import appeng.parts.PartBasicState;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.ConfigManager;
import appeng.util.Platform;
import appeng.util.inv.IAEAppEngInventory;
import appeng.util.inv.InvOperation;
import appeng.util.inv.filter.IAEItemFilter;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.github.glodblock.eae.common.EAEConfig;
import com.github.glodblock.eae.common.item.ItemEntitySpeedCard;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.items.IItemHandler;

import java.util.Arrays;
import java.util.List;

/**
 * Entity Speed Ticker (ExtendedAE-Plus): ticks the ITickable tile entity it faces extra times
 * per game tick, paid in AE power. Speed = product of the installed acceleration cards, capped
 * by the highest card (x2:8, x4:64, x8:256, x16:1024). Power per tick follows EAE-Plus's curve.
 */
public class PartEntitySpeedTicker extends PartBasicState implements IGridTickable, IAEAppEngInventory {

    private final AppEngInternalInventory cards = new AppEngInternalInventory(this, 8, 1, new IAEItemFilter() {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            return stack.getItem() instanceof ItemEntitySpeedCard;
        }
    });
    private final IConfigManager cm = new ConfigManager((manager, setting, value) -> { });
    private boolean enabled = true;
    private boolean redstoneControl = false;
    private boolean powerOk = true;
    private int speed = -1;

    public PartEntitySpeedTicker(ItemStack is) {
        super(is);
        this.getProxy().setIdlePowerUsage(1);
    }

    public int getSpeed() {
        if (this.speed < 0) {
            int product = 1;
            int highest = 0;
            for (ItemStack s : this.cards) {
                if (!s.isEmpty()) {
                    int m = ItemEntitySpeedCard.multiplier(s);
                    product = Math.min(1 << 20, product * m);
                    highest = Math.max(highest, m);
                }
            }
            this.speed = highest == 0 ? 0 : Math.min(product, ItemEntitySpeedCard.cap(highest));
        }
        return this.speed;
    }

    /** AE per game tick at this speed (EAE-Plus: base*4 for x2, base*2^(1.5*log2)*2 up to 256, base*2^(2.5*log2) above). */
    public double getPowerPerTick() {
        int s = this.getSpeed();
        if (s <= 1) {
            return 0;
        }
        int log2 = Integer.numberOfTrailingZeros(Integer.highestOneBit(s));
        double base = EAEConfig.tickerCost;
        return s == 2 ? base * 4 : s <= 256 ? base * (1L << (int) (1.5 * log2)) * 2 : base * (1L << (int) (2.5 * log2));
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public boolean isRedstoneControl() {
        return this.redstoneControl;
    }

    public boolean isPowerOk() {
        return this.powerOk;
    }

    public void setEnabled(boolean v) {
        this.enabled = v;
        this.getHost().markForSave();
    }

    public void setRedstoneControl(boolean v) {
        this.redstoneControl = v;
        this.getHost().markForSave();
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 1, false, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!this.enabled || !this.getProxy().isActive() || this.getSpeed() <= 1
                || (this.redstoneControl && !this.getHost().hasRedstone(this.getSide()))) {
            return TickRateModulation.SAME;
        }
        TileEntity self = this.getHost().getTile();
        TileEntity target = self.getWorld().getTileEntity(self.getPos().offset(this.getSide().getFacing()));
        if (!(target instanceof ITickable) || target.isInvalid()
                || Arrays.asList(EAEConfig.tickerBlacklist).contains(String.valueOf(target.getBlockType().getRegistryName()))) {
            return TickRateModulation.SAME;
        }
        double need = this.getPowerPerTick();
        try {
            IEnergyGrid e = this.getProxy().getEnergy();
            this.powerOk = e.extractAEPower(need, Actionable.SIMULATE, PowerMultiplier.CONFIG) >= need - 0.001;
            if (!this.powerOk) {
                return TickRateModulation.SAME;
            }
            e.extractAEPower(need, Actionable.MODULATE, PowerMultiplier.CONFIG);
        } catch (GridAccessException ex) {
            return TickRateModulation.SAME;
        }
        ITickable t = (ITickable) target;
        for (int i = 1; i < this.getSpeed() && !target.isInvalid(); i++) {
            t.update();
        }
        return TickRateModulation.SAME;
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(3, 3, 14, 13, 13, 16);
        bch.addBox(4, 4, 12, 12, 12, 14);
        bch.addBox(5, 5, 11, 11, 11, 12);
    }

    @Override
    public float getCableConnectionLength(AECableType cable) {
        return 5;
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            EAEGui.ENTITY_SPEED_TICKER.open(player, this);
        }
        return true;
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.cm;
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        return "upgrades".equals(name) ? this.cards : null;
    }

    @Override
    public void saveChanges() {
        this.getHost().markForSave();
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        this.speed = -1;
        this.getHost().markForSave();
    }

    @Override
    public void getDrops(List<ItemStack> drops, boolean wrenched) {
        for (ItemStack s : this.cards) {
            if (!s.isEmpty()) {
                drops.add(s);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.cards.readFromNBT(data, "cards");
        this.enabled = !data.hasKey("enabled") || data.getBoolean("enabled");
        this.redstoneControl = data.getBoolean("redstoneControl");
        this.speed = -1;
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        this.cards.writeToNBT(data, "cards");
        data.setBoolean("enabled", this.enabled);
        data.setBoolean("redstoneControl", this.redstoneControl);
    }

    @Override
    public IPartModel getStaticModels() {
        return EAEPartModels.ENTITY_SPEED_TICKER.get(this.isActive(), this.isPowered());
    }
}
