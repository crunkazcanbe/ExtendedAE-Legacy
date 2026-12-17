package com.github.glodblock.eae.common.block;

import appeng.block.misc.BlockInscriber;
import com.github.glodblock.eae.common.tile.TileExInscriber;

/**
 * Everything — the GUI, the TESR, the press animation — is inherited: AE2 opens its inscriber
 * GUI for any TileInscriber, and 1.12 resolves TESRs by walking up the tile's superclasses.
 */
public class BlockExInscriber extends BlockInscriber {

    public BlockExInscriber() {
        this.setTileEntity(TileExInscriber.class);
    }
}
