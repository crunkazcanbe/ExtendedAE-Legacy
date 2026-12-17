package com.github.glodblock.eae.common.parts;

import appeng.util.SettingsFrom;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.parts.IPartModel;
import appeng.parts.automation.PartLevelEmitter;
import appeng.util.Platform;
import com.github.glodblock.eae.client.gui.EAEGui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.lang.reflect.Field;

/**
 * Level emitter with hysteresis: turns on at the upper threshold and stays on until the amount
 * drops below the lower one. AE2 keeps the measured amount and the last output in private
 * fields, read here by reflection (cached Field, no coremod).
 */
public class PartThresholdLevelEmitter extends PartLevelEmitter {

    private static final Field LAST_VALUE = ObfuscationReflectionHelper.findField(PartLevelEmitter.class, "lastReportedValue");
    private static final Field PREV_STATE = ObfuscationReflectionHelper.findField(PartLevelEmitter.class, "prevState");

    private long upper;
    private long lower;

    public PartThresholdLevelEmitter(ItemStack is) {
        super(is);
    }

    public long getUpper() {
        return this.upper;
    }

    public long getLower() {
        return this.lower;
    }

    public void setThresholds(long upper, long lower) {
        this.upper = Math.max(0, upper);
        this.lower = Math.max(0, lower);
        // AE2's setter re-evaluates the output; the single-threshold value itself is unused here
        this.setReportingValue(this.upper);
        this.getHost().markForSave();
    }

    @Override
    public boolean isLevelEmitterOn() {
        if (Platform.isClient() || !this.getProxy().isActive()) {
            return super.isLevelEmitterOn();
        }
        if (this.lower > this.upper) {
            return false;
        }
        try {
            long value = LAST_VALUE.getLong(this);
            boolean prev = PREV_STATE.getBoolean(this);
            boolean flip = this.getConfigManager().getSetting(Settings.REDSTONE_EMITTER) == RedstoneMode.LOW_SIGNAL;
            boolean active = (flip != prev) ? value >= this.lower : value >= this.upper;
            return flip != active;
        } catch (IllegalAccessException e) {
            return super.isLevelEmitterOn();
        }
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (Platform.isServer()) {
            EAEGui.THRESHOLD_LEVEL_EMITTER.open(player, this);
        }
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.upper = data.getLong("upperValue");
        this.lower = data.getLong("lowerValue");
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setLong("upperValue", this.upper);
        data.setLong("lowerValue", this.lower);
    }

    @Override
    public IPartModel getStaticModels() {
        return EAEPartModels.thresholdEmitter(this.isLevelEmitterOn(), this.isActive(), this.isPowered());
    }

    /** Memory card / dismantle: also carry this part's own fields. */
    @Override
    protected NBTTagCompound downloadSettings(SettingsFrom from, NBTTagCompound out) {
        super.downloadSettings(from, out);
        out.setLong("upperValue", this.upper);
        out.setLong("lowerValue", this.lower);
        return out;
    }

    @Override
    public void uploadSettings(SettingsFrom from, NBTTagCompound in, EntityPlayer player) {
        super.uploadSettings(from, in, player);
        this.setThresholds(in.getLong("upperValue"), in.getLong("lowerValue"));
    }
}
