package com.github.glodblock.eae.common.item;

import appeng.api.parts.IPart;
import com.github.glodblock.eae.common.me.LivePartNBT;
import appeng.api.parts.IPartHost;
import appeng.parts.PartPlacement;
import appeng.tile.AEBaseTile;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;
import java.util.List;

/** Packaged Device: right-click like the device itself to unpack it with its saved contents. */
public class ItemPackage extends Item {

    public ItemPackage() {
        this.setMaxStackSize(1);
    }

    private static ItemStack inside(ItemStack pkg) {
        return pkg.hasTagCompound() ? new ItemStack(pkg.getTagCompound().getCompoundTag("item")) : ItemStack.EMPTY;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack pkg = player.getHeldItem(hand);
        NBTTagCompound tag = pkg.getTagCompound();
        if (tag == null) {
            return EnumActionResult.FAIL;
        }
        if (w.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        NBTTagCompound data = tag.getCompoundTag("data");
        if ("part".equals(tag.getString("kind"))) {
            ItemStack partStack = inside(pkg);
            PartPlacement.Placement at = PartPlacement.getPartPlacement(player, w, partStack, pos, side);
            IPart part = at == null ? null : PartPlacement.placePart(player, w, partStack, at.pos(), at.side(), hand);
            if (part == null) {
                return EnumActionResult.FAIL;
            }
            LivePartNBT.load(part, data);
            TileEntity host = w.getTileEntity(at.pos());
            if (host instanceof IPartHost) {
                ((IPartHost) host).markForSave();
                ((IPartHost) host).markForUpdate();
            }
        } else {
            Block block = Block.REGISTRY.getObject(new ResourceLocation(tag.getString("block")));
            BlockPos at = w.getBlockState(pos).getBlock().isReplaceable(w, pos) ? pos : pos.offset(side);
            if (!w.getBlockState(at).getBlock().isReplaceable(w, at) || !player.canPlayerEdit(at, side, pkg)
                    || !w.mayPlace(block, at, false, side, player)) {
                return EnumActionResult.FAIL;
            }
            @SuppressWarnings("deprecation")
            IBlockState st = block.getStateFromMeta(tag.getInteger("meta"));
            w.setBlockState(at, st, 3);
            TileEntity te = w.getTileEntity(at);
            if (te != null) {
                data.setInteger("x", at.getX());
                data.setInteger("y", at.getY());
                data.setInteger("z", at.getZ());
                te.readFromNBT(data);
                te.markDirty();
                if (te instanceof AEBaseTile) {
                    ((AEBaseTile) te).markForUpdate();
                }
            }
        }
        if (!player.isCreative()) {
            pkg.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World w, List<String> lines, ITooltipFlag flag) {
        ItemStack in = inside(stack);
        if (!in.isEmpty()) {
            lines.add(I18n.format("tooltip.extendedae.package", in.getDisplayName()));
        }
    }
}
