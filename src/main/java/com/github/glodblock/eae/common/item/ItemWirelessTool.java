package com.github.glodblock.eae.common.item;

import com.github.glodblock.eae.common.tile.TileWireless;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;
import java.util.List;

/** ME Wireless Setup Kit: click two connectors/hubs to link them; sneak-use in the air to clear. */
public class ItemWirelessTool extends Item {

    public ItemWirelessTool() {
        this.setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof TileWireless)) {
            return EnumActionResult.PASS;
        }
        if (w.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        ItemStack stack = player.getHeldItem(hand);
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey("first")) {
            NBTTagCompound t = new NBTTagCompound();
            t.setLong("first", pos.toLong());
            t.setInteger("dim", w.provider.getDimension());
            stack.setTagCompound(t);
            player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.wireless.first", pos.getX(), pos.getY(), pos.getZ()), true);
            return EnumActionResult.SUCCESS;
        }
        BlockPos first = BlockPos.fromLong(tag.getLong("first"));
        TileEntity a = tag.getInteger("dim") == w.provider.getDimension() && w.isBlockLoaded(first) ? w.getTileEntity(first) : null;
        stack.setTagCompound(null);
        boolean ok = a instanceof TileWireless && TileWireless.link((TileWireless) a, (TileWireless) te);
        player.sendStatusMessage(new TextComponentTranslation(ok ? "chat.extendedae.wireless.linked" : "chat.extendedae.wireless.fail"), true);
        return EnumActionResult.SUCCESS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking() && stack.hasTagCompound()) {
            stack.setTagCompound(null);
            if (!w.isRemote) {
                player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.wireless.clear"), true);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World w, List<String> lines, ITooltipFlag flag) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("first")) {
            BlockPos p = BlockPos.fromLong(stack.getTagCompound().getLong("first"));
            lines.add(I18n.format("tooltip.extendedae.wireless_tool.first", p.getX(), p.getY(), p.getZ()));
        }
        lines.add(I18n.format("tooltip.extendedae.wireless_tool.use"));
    }
}
