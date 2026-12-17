package com.github.glodblock.eae.common.block;

import appeng.api.AEApi;
import appeng.block.AEBaseTileBlock;
import appeng.core.AEConfig;
import appeng.core.AppEng;
import appeng.client.render.effects.LightningFX;
import appeng.util.Platform;
import com.github.glodblock.eae.common.tile.TileExCharger;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;
import java.util.Random;

public class BlockExCharger extends AEBaseTileBlock {

    public BlockExCharger() {
        super(Material.IRON);
        this.setTileEntity(TileExCharger.class);
        this.setLightOpacity(2);
        this.setFullSize(this.setOpaque(false));
    }

    @Override
    public boolean onActivated(World w, BlockPos pos, EntityPlayer player, EnumHand hand, @Nullable ItemStack heldItem,
                               EnumFacing side, float hitX, float hitY, float hitZ) {
        if (player.isSneaking()) {
            return false;
        }
        if (Platform.isServer()) {
            TileExCharger tile = this.getTileEntity(w, pos);
            if (tile != null) {
                tile.activate(player);
            }
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World w, BlockPos pos, Random r) {
        if (!AEConfig.instance().isEnableEffects() || r.nextFloat() < 0.98) {
            return;
        }
        TileExCharger tile = this.getTileEntity(w, pos);
        if (tile == null) {
            return;
        }
        boolean anyCharged = false;
        for (int slot = 0; slot < TileExCharger.SLOTS; slot++) {
            if (AEApi.instance().definitions().materials().certusQuartzCrystalCharged()
                    .isSameAs(tile.getInternalInventory().getStackInSlot(slot))) {
                anyCharged = true;
                break;
            }
        }
        if (!anyCharged) {
            return;
        }
        for (int bolts = 0; bolts < 3; bolts++) {
            if (AppEng.proxy.shouldAddParticles(r)) {
                LightningFX fx = new LightningFX(w, 0.5 + pos.getX(), 0.5 + pos.getY(), 0.5 + pos.getZ(), 0, 0, 0);
                Minecraft.getMinecraft().effectRenderer.addEffect(fx);
            }
        }
    }
}
