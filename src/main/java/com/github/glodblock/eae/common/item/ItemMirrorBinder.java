package com.github.glodblock.eae.common.item;

import appeng.api.parts.IPartHost;
import appeng.api.parts.SelectedPart;
import com.github.glodblock.eae.common.tile.TileMirrorInterface;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Mirror Pattern Binder: sneak-right-click an interface to record it as master, right-click a
 * mirror to bind it (or unbind it when nothing is recorded), sneak-right-click air to clear.
 */
public class ItemMirrorBinder extends Item {

    public ItemMirrorBinder() {
        this.setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        TileEntity te = w.getTileEntity(pos);
        ItemStack stack = player.getHeldItem(hand);
        if (te instanceof TileMirrorInterface && !player.isSneaking()) {
            if (!w.isRemote) {
                TileMirrorInterface m = (TileMirrorInterface) te;
                NBTTagCompound t = stack.getTagCompound();
                if (t != null && t.hasKey("master")) {
                    m.bind(BlockPos.fromLong(t.getLong("master")), t.getInteger("dim"), t.getInteger("side"));
                    player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.mirror.bind"), true);
                } else {
                    m.unbind();
                    player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.mirror.unbind"), true);
                }
            }
            return EnumActionResult.SUCCESS;
        }
        if (!player.isSneaking()) {
            return EnumActionResult.PASS;
        }
        int partSide = -1;
        if (te instanceof IPartHost) {
            SelectedPart sp = ((IPartHost) te).selectPart(new Vec3d(hx, hy, hz));
            partSide = sp.part == null ? -1 : sp.side.ordinal();
        }
        if (TileMirrorInterface.interfaceAt(w, pos, partSide) == null) {
            return EnumActionResult.PASS;
        }
        if (!w.isRemote) {
            NBTTagCompound t = new NBTTagCompound();
            t.setLong("master", pos.toLong());
            t.setInteger("dim", w.provider.getDimension());
            t.setInteger("side", partSide);
            stack.setTagCompound(t);
            player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.mirror.select", pos.getX(), pos.getY(), pos.getZ()), true);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking() && stack.hasTagCompound()) {
            stack.setTagCompound(null);
            if (!w.isRemote) {
                player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.mirror.clear"), true);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World w, List<String> lines, ITooltipFlag flag) {
        if (stack.hasTagCompound()) {
            BlockPos p = BlockPos.fromLong(stack.getTagCompound().getLong("master"));
            lines.add(I18n.format("tooltip.extendedae.mirror_binder.master", p.getX(), p.getY(), p.getZ()));
        }
        lines.add(I18n.format("tooltip.extendedae.mirror_binder.use"));
    }
}
