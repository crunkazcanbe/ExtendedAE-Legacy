package com.github.glodblock.eae.common.item;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.parts.PartItemStack;
import appeng.api.parts.SelectedPart;
import com.github.glodblock.eae.common.EAEConfig;
import com.github.glodblock.eae.common.EAEItemAndBlock;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.List;

/**
 * ME Packing Tape: sneak + right-click a listed ME device (block or cable part) to pack it,
 * with all its settings and contents, into a Packaged Device. Uses 1 durability.
 */
public class ItemPackingTape extends Item {

    public ItemPackingTape() {
        this.setMaxStackSize(1);
        this.setMaxDamage(127);
    }

    private static boolean listed(String id) {
        return Arrays.asList(EAEConfig.packable).contains(id);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        if (!player.isSneaking()) {
            return EnumActionResult.PASS;
        }
        TileEntity te = w.getTileEntity(pos);
        if (te == null) {
            return EnumActionResult.PASS;
        }
        IBlockState st = w.getBlockState(pos);
        NBTTagCompound pkg = new NBTTagCompound();
        ItemStack shown;
        IPart part = null;
        SelectedPart sp = null;
        if (te instanceof IPartHost) {
            sp = ((IPartHost) te).selectPart(new Vec3d(hx, hy, hz));
            part = sp.part;
            if (part == null) {
                return EnumActionResult.PASS;
            }
            shown = part.getItemStack(PartItemStack.WRENCH);
            if (!listed(shown.getItem().getRegistryName() + "@" + shown.getMetadata())) {
                return EnumActionResult.PASS;
            }
        } else {
            if (!listed(String.valueOf(st.getBlock().getRegistryName()))) {
                return EnumActionResult.PASS;
            }
            shown = st.getBlock().getPickBlock(st, null, w, pos, player);
        }
        if (w.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        NBTTagCompound data = new NBTTagCompound();
        if (part != null) {
            part.writeToNBT(data);
            pkg.setString("kind", "part");
            ((IPartHost) te).removePart(sp.side, false);
        } else {
            te.writeToNBT(data);
            pkg.setString("kind", "block");
            pkg.setString("block", String.valueOf(st.getBlock().getRegistryName()));
            pkg.setInteger("meta", st.getBlock().getMetaFromState(st));
            // drop nothing: the tile is gone before the block breaks
            w.removeTileEntity(pos);
            w.setBlockToAir(pos);
        }
        pkg.setTag("item", shown.writeToNBT(new NBTTagCompound()));
        pkg.setTag("data", data);
        ItemStack out = new ItemStack(EAEItemAndBlock.PACKAGE);
        out.setTagCompound(pkg);
        if (!player.inventory.addItemStackToInventory(out)) {
            player.dropItem(out, false);
        }
        player.getHeldItem(hand).damageItem(1, player);
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World w, List<String> lines, ITooltipFlag flag) {
        lines.add(I18n.format("tooltip.extendedae.me_packing_tape"));
    }
}
