package com.github.glodblock.eae.common.block;

import appeng.block.AEBaseTileBlock;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.github.glodblock.eae.common.tile.TileTagInterface;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class BlockTagInterface extends AEBaseTileBlock {

    public BlockTagInterface() {
        super(Material.IRON);
        this.setTileEntity(TileTagInterface.class);
    }

    @Override
    public boolean onActivated(World w, BlockPos pos, EntityPlayer player, EnumHand hand, @Nullable ItemStack held,
                               EnumFacing side, float hx, float hy, float hz) {
        if (player.isSneaking()) {
            return false;
        }
        TileEntity te = w.getTileEntity(pos);
        if (!w.isRemote && te instanceof TileTagInterface) {
            EAEGui.TAG_INTERFACE.openTile(player, te);
        }
        return true;
    }
}
