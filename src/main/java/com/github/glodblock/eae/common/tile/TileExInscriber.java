package com.github.glodblock.eae.common.tile;

import appeng.tile.misc.TileInscriber;

/**
 * An inscriber that finishes in a fifth of the time. AE2 drives the press off
 * getMaxProcessingTime(), so that's the only thing that has to change — recipes, upgrades,
 * the GUI and the press animation are all AE2's.
 */
public class TileExInscriber extends TileInscriber {

    /** AE2's inscriber uses 100. */
    private static final int MAX_PROCESSING_TIME = 20;

    public TileExInscriber() {
        // it runs five times as often, so it idles hungrier than a plain inscriber
        this.getProxy().setIdlePowerUsage(4.0);
    }

    @Override
    public int getMaxProcessingTime() {
        return MAX_PROCESSING_TIME;
    }
}
