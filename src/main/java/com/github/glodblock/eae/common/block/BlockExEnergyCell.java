package com.github.glodblock.eae.common.block;

import appeng.block.networking.BlockDenseEnergyCell;
import com.github.glodblock.eae.common.tile.TileExEnergyCell;

public class BlockExEnergyCell extends BlockDenseEnergyCell {

    public BlockExEnergyCell() {
        this.setTileEntity(TileExEnergyCell.class);
    }

    @Override
    public double getMaxPower() {
        return TileExEnergyCell.MAX_POWER;
    }
}
