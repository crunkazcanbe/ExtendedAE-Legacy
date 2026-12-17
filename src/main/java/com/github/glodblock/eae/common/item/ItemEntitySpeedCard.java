package com.github.glodblock.eae.common.item;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Entity Acceleration Card, meta 0..3 = x2 / x4 / x8 / x16 (ExtendedAE-Plus). */
public class ItemEntitySpeedCard extends Item {

    public static final int[] MULT = {2, 4, 8, 16};

    public ItemEntitySpeedCard() {
        this.setHasSubtypes(true);
    }

    public static int multiplier(ItemStack s) {
        return MULT[Math.min(3, Math.max(0, s.getMetadata()))];
    }

    /** Highest card caps the product: x2 -> 8, x4 -> 64, x8 -> 256, x16 -> 1024. */
    public static int cap(int highest) {
        return highest >= 16 ? 1024 : highest >= 8 ? 256 : highest >= 4 ? 64 : 8;
    }

    @Override
    public String getTranslationKey(ItemStack s) {
        return super.getTranslationKey(s) + ".x" + multiplier(s);
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (this.isInCreativeTab(tab)) {
            for (int i = 0; i < MULT.length; i++) {
                items.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack s, @Nullable World w, List<String> lines, ITooltipFlag flag) {
        lines.add(I18n.format("tooltip.extendedae.entity_speed_card", multiplier(s), cap(multiplier(s))));
    }
}
