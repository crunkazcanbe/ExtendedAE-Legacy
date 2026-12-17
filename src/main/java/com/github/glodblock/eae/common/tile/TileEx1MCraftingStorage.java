package com.github.glodblock.eae.common.tile;

import com.github.glodblock.eae.common.EAEItemAndBlock;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * A 1024k (1M) ME crafting storage — the same getStorageBytes() trick as the 256k, just a
 * bigger number. AE2's crafting CPU sums getStorageBytes() across all connected tiles.
 */
public class TileEx1MCraftingStorage extends appeng.tile.crafting.TileCraftingStorageTile {

    public static final int STORAGE_BYTES = 1024 * 1024;

    @Override
    public int getStorageBytes() {
        return STORAGE_BYTES;
    }

    @Override
    protected @NotNull ItemStack getItemFromTile(Object obj) {
        return new ItemStack(EAEItemAndBlock.EX_CRAFTING_STORAGE_1M);
    }
}
