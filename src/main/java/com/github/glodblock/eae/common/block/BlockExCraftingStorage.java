package com.github.glodblock.eae.common.block;

import appeng.block.crafting.BlockCraftingUnit;
import com.github.glodblock.eae.common.tile.TileExCraftingStorage;

/**
 * Declaring STORAGE_64K keeps AE2's own type checks happy; the real size comes from the tile.
 * Extending BlockCraftingUnit also means AE2's crafting cubes see us as a neighbour and connect.
 */
public class BlockExCraftingStorage extends BlockCraftingUnit {

    public BlockExCraftingStorage() {
        super(CraftingUnitType.STORAGE_64K);
        this.setTileEntity(TileExCraftingStorage.class);
    }
}
