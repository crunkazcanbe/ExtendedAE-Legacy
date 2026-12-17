package com.github.glodblock.eae.common.item;

import appeng.api.parts.IPart;
import com.github.glodblock.eae.common.me.LivePartNBT;
import appeng.api.parts.IPartHost;
import appeng.api.parts.SelectedPart;
import appeng.parts.automation.PartExportBus;
import appeng.parts.automation.PartImportBus;
import com.github.glodblock.eae.common.EAEItemAndBlock;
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
import java.util.List;

/** Right-click an AE2 import/export bus to turn it into the accelerated one, keeping its settings. */
public class ItemIOBusUpgrade extends Item {

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, EnumHand hand) {
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof IPartHost)) {
            return EnumActionResult.PASS;
        }
        IPartHost host = (IPartHost) te;
        SelectedPart sp = host.selectPart(new Vec3d(hx, hy, hz));
        IPart old = sp.part;
        Item to = old == null ? null : old.getClass() == PartImportBus.class ? EAEItemAndBlock.EX_IMPORT_BUS
                : old.getClass() == PartExportBus.class ? EAEItemAndBlock.EX_EXPORT_BUS : null;
        if (to == null) {
            return EnumActionResult.PASS;
        }
        if (w.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        NBTTagCompound data = new NBTTagCompound();
        old.writeToNBT(data);
        host.removePart(sp.side, false);
        host.addPart(new ItemStack(to), sp.side, player, hand);
        IPart now = host.getPart(sp.side);
        if (now != null) {
            LivePartNBT.load(now, data);
            host.markForSave();
            host.markForUpdate();
        }
        if (!player.isCreative()) {
            player.getHeldItem(hand).shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World w, List<String> lines, ITooltipFlag flag) {
        lines.add(I18n.format("tooltip.extendedae.io_bus_upgrade"));
    }
}
