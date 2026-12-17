package com.github.glodblock.eae.common.tile;

import com.github.glodblock.eae.common.EAEItemAndBlock;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * A 256k crafting storage. AE2's crafting CPU multiblock accepts any TileCraftingTile and just
 * sums getStorageBytes(), so all this has to do is report a bigger number.
 */
public class TileExCraftingStorage extends appeng.tile.crafting.TileCraftingStorageTile {

    public static final int STORAGE_BYTES = 256 * 1024;

    @Override
    public int getStorageBytes() {
        return STORAGE_BYTES;
    }

    @Override
    protected @NotNull ItemStack getItemFromTile(Object obj) {
        // AE2's version maps bytes back to one of its own four blocks and would drop the wrong item
        return new ItemStack(EAEItemAndBlock.EX_CRAFTING_STORAGE);
    }
}
