package com.github.glodblock.eae.common.block;

import appeng.block.crafting.BlockCraftingUnit;
import com.github.glodblock.eae.common.tile.TileEx1MCraftingStorage;

public class BlockEx1MCraftingStorage extends BlockCraftingUnit {

    public BlockEx1MCraftingStorage() {
        super(CraftingUnitType.STORAGE_64K);
        this.setTileEntity(TileEx1MCraftingStorage.class);
    }
}
