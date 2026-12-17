package com.github.glodblock.eae.common.block;

import appeng.block.AEBaseTileBlock;
import com.github.glodblock.eae.client.gui.EAEGui;
import com.github.glodblock.eae.common.tile.TileWireless;
import com.github.glodblock.eae.common.tile.TileWirelessHub;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

/** ME Wireless Connector / Hub. Texture = cable colour while linked, "off" otherwise. */
public class BlockWireless extends AEBaseTileBlock {

    /** AEColor ordinal (16 = fluix/transparent). */
    public static final PropertyInteger COLOR = PropertyInteger.create("color", 0, 16);
    public static final PropertyBool ON = PropertyBool.create("on");

    private final boolean hub;

    public BlockWireless(boolean hub) {
        super(Material.IRON);
        this.hub = hub;
        this.setTileEntity(hub ? TileWirelessHub.class : TileWireless.class);
        this.setDefaultState(this.getDefaultState().withProperty(COLOR, 16).withProperty(ON, false));
    }

    @Override
    protected IProperty[] getAEStates() {
        return new IProperty[] {COLOR, ON};
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess w, BlockPos pos) {
        TileEntity te = w.getTileEntity(pos);
        if (te instanceof TileWireless) {
            TileWireless t = (TileWireless) te;
            return state.withProperty(COLOR, t.getColor().ordinal()).withProperty(ON, t.isConnected());
        }
        return state;
    }

    @Override
    public boolean onActivated(World w, BlockPos pos, EntityPlayer player, EnumHand hand, @Nullable ItemStack held,
                               EnumFacing side, float hx, float hy, float hz) {
        if (player.isSneaking() || (held != null && !held.isEmpty())) {
            return false;
        }
        TileEntity te = w.getTileEntity(pos);
        if (!w.isRemote && te instanceof TileWireless) {
            TileWireless t = (TileWireless) te;
            if (this.hub) {
                EAEGui.WIRELESS_HUB.openTile(player, te);
            } else if (t.getLinks().isEmpty()) {
                player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.wireless.unlinked"), true);
            } else {
                BlockPos o = t.getLinks().get(0);
                player.sendStatusMessage(new TextComponentTranslation("chat.extendedae.wireless.status", o.getX(), o.getY(), o.getZ(),
                        String.format("%.1f", t.getPowerUse()), t.isConnected() ? "§aOK" : "§cOFF"), true);
            }
        }
        return true;
    }

    @Override
    public void breakBlock(World w, BlockPos pos, IBlockState state) {
        TileEntity te = w.getTileEntity(pos);
        if (te instanceof TileWireless && !w.isRemote) {
            ((TileWireless) te).unlinkAll();
        }
        super.breakBlock(w, pos, state);
    }
}
