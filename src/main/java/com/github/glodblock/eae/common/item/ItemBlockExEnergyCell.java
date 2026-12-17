package com.github.glodblock.eae.common.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.block.AEBaseItemBlock;
import appeng.block.networking.BlockEnergyCell;
import appeng.util.Platform;
import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * AE2's own AEBaseItemBlockChargeable hardcodes the capacity to either 200k or 1.6M in a private
 * method, so any cell that isn't one of AE2's two reports the wrong maximum. This reads the real
 * capacity off the block instead — which also makes the cell chargeable in a charger.
 */
public class ItemBlockExEnergyCell extends AEBaseItemBlock implements IAEItemPowerStorage {

    private static final String POWER_TAG = "internalCurrentPower";

    public ItemBlockExEnergyCell(Block block) {
        super(block);
    }

    private double maxPower() {
        Block block = Block.getBlockFromItem(this);
        return block instanceof BlockEnergyCell ? ((BlockEnergyCell) block).getMaxPower() : 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addCheckedInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        double max = this.maxPower();
        if (max <= 0) {
            return;
        }
        double current = this.getAECurrentPower(stack);
        lines.add(String.format("Stored Energy: %s / %s AE (%.1f%%)",
                format(current), format(max), current / max * 100D));
    }

    private static String format(double ae) {
        if (ae >= 1_000_000D) {
            return String.format("%.2fM", ae / 1_000_000D);
        }
        if (ae >= 1_000D) {
            return String.format("%.2fk", ae / 1_000D);
        }
        return String.format("%.0f", ae);
    }

    @Override
    public double injectAEPower(ItemStack is, double amount, Actionable mode) {
        double current = this.getAECurrentPower(is);
        double required = this.maxPower() - current;
        double overflow = Math.max(0, amount - required);
        if (mode == Actionable.MODULATE) {
            setInternal(is, current + Math.min(required, amount));
        }
        return overflow;
    }

    @Override
    public double extractAEPower(ItemStack is, double amount, Actionable mode) {
        double current = this.getAECurrentPower(is);
        double fulfillable = Math.min(amount, current);
        if (mode == Actionable.MODULATE) {
            setInternal(is, current - fulfillable);
        }
        return fulfillable;
    }

    @Override
    public double getAEMaxPower(ItemStack is) {
        return this.maxPower();
    }

    @Override
    public double getAECurrentPower(ItemStack is) {
        NBTTagCompound nbt = is.getTagCompound();
        return nbt == null ? 0 : nbt.getDouble(POWER_TAG);
    }

    @Override
    public AccessRestriction getPowerFlow(ItemStack is) {
        return AccessRestriction.WRITE;
    }

    private static void setInternal(ItemStack is, double amt) {
        Platform.openNbtData(is).setDouble(POWER_TAG, amt);
    }
}
