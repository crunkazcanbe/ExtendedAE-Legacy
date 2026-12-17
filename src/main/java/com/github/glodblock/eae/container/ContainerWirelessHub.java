package com.github.glodblock.eae.container;

import appeng.container.AEBaseContainer;
import appeng.container.guisync.GuiSync;
import com.github.glodblock.eae.common.tile.TileWireless;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** Wireless hub: syncs power + channels; "unlink" = port index from the X buttons. */
public class ContainerWirelessHub extends AEBaseContainer implements IValueReceiver {

    public final TileWireless hub;
    @GuiSync(0)
    public long power100;
    @GuiSync(1)
    public long channels;

    public ContainerWirelessHub(InventoryPlayer ip, TileWireless hub) {
        super(ip, hub, null);
        this.hub = hub;
    }

    @Override
    public void detectAndSendChanges() {
        this.power100 = Math.round(this.hub.getPowerUse() * 100);
        this.channels = this.hub.usedChannels();
        super.detectAndSendChanges();
    }

    @Override
    public void receiveValue(String key, String value) {
        List<BlockPos> links = this.hub.getLinks();
        int i = Integer.parseInt(value);
        if ("unlink".equals(key) && i >= 0 && i < links.size()) {
            this.hub.unlink(links.get(i));
        }
    }
}
