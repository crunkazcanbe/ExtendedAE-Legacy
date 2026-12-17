package com.github.glodblock.eae.common.block;

import appeng.block.AEBaseTileBlock;
import com.github.glodblock.eae.common.tile.TileMirrorInterface;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Mirror Pattern Interface: no GUI (the patterns are copies); right-click shows the binding. */
public class BlockMirrorInterface extends AEBaseTileBlock {

    public BlockMirrorInterface() {
        super(Material.IRON);
        this.setTileEntity(TileMirrorInterface.class);
    }

    @Override
    public boolean onActivated(World w, BlockPos pos, EntityPlayer player, EnumHand hand, @Nullable ItemStack held,
                               EnumFacing side, float hx, float hy, float hz) {
        if (player.isSneaking() || (held != null && !held.isEmpty())) {
            return false;
        }
        TileEntity te = w.getTileEntity(pos);
        if (!w.isRemote && te instanceof TileMirrorInterface) {
            TileMirrorInterface t = (TileMirrorInterface) te;
            BlockPos m = t.getMaster();
            player.sendStatusMessage(m == null ? new TextComponentTranslation("chat.extendedae.mirror.unbound")
                    : new TextComponentTranslation("chat.extendedae.mirror.bound", m.getX(), m.getY(), m.getZ(), t.patternCount()), true);
        }
        return true;
    }
}
