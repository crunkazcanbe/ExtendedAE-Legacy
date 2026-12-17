package com.github.glodblock.eae.common.tile;

/** ME Wireless Hub: a wireless connector with 8 ports. */
public class TileWirelessHub extends TileWireless {

    @Override
    public int maxLinks() {
        return 8;
    }
}
