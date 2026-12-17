package com.github.glodblock.eae.common.tile;

import appeng.tile.networking.EAEEnergyCellHook;
import appeng.tile.networking.TileDenseEnergyCell;

/**
 * 16x a dense energy cell. Everything else — fill-level block states, charging, dismantling —
 * is AE2's, it just holds more.
 */
public class TileExEnergyCell extends TileDenseEnergyCell {

    public static final double MAX_POWER = 25_600_000D;

    public TileExEnergyCell() {
        EAEEnergyCellHook.setMaxPower(this, MAX_POWER);
    }
}
