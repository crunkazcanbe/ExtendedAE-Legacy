package com.github.glodblock.eae.common.item;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.parts.PartPlacement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;

import java.util.function.Function;

/**
 * Minimal AE2 part item. AE2 asks an IPartItem to build the IPart when the player places
 * it on a cable, so one generic item class covers every part this mod adds — pass it the
 * part's constructor and it does the rest.
 */
public class ItemExPart<P extends IPart> extends Item implements IPartItem<P> {

    private final Function<ItemStack, P> factory;

    public ItemExPart(Function<ItemStack, P> factory) {
        this.factory = factory;
        this.setMaxStackSize(64);
    }

    /** Same as AE2's ItemPart: lets the part go onto any block face (creating a cable bus there). */
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        return PartPlacement.place(player.getHeldItem(hand), pos, side, player, hand, w);
    }

    @Override
    public P createPartFromItemStack(ItemStack is) {
        return this.factory.apply(is);
    }
}
