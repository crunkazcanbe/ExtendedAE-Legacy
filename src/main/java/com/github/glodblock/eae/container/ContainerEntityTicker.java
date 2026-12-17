package com.github.glodblock.eae.container;

import appeng.container.guisync.GuiSync;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.container.slot.AppEngSlot;
import appeng.util.Platform;
import com.github.glodblock.eae.common.parts.PartEntitySpeedTicker;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.items.IItemHandler;

/** Entity Speed Ticker: 8 acceleration-card slots + status for the GUI. */
public class ContainerEntityTicker extends ContainerUpgradeable implements IValueReceiver {

    @GuiSync(20)
    public long speed;
    @GuiSync(21)
    public long power;
    @GuiSync(22)
    public boolean enabled = true;
    @GuiSync(23)
    public boolean redstone;
    @GuiSync(24)
    public boolean powerOk = true;

    private final PartEntitySpeedTicker ticker;

    public ContainerEntityTicker(InventoryPlayer ip, PartEntitySpeedTicker t) {
        super(ip, t);
        this.ticker = t;
    }

    @Override
    protected int getHeight() {
        return 186;
    }

    @Override
    public int availableUpgrades() {
        return 0; // the GUI draws its own 2x4 card panel
    }

    @Override
    protected void setupConfig() {
        IItemHandler cards = this.getUpgradeable().getInventoryByName("upgrades");
        for (int i = 0; i < 8; i++) {
            this.addSlotToContainer(new AppEngSlot(cards, i, 187 + (i / 4) * 18, 8 + (i % 4) * 18));
        }
    }

    @Override
    public void detectAndSendChanges() {
        if (Platform.isServer()) {
            this.speed = this.ticker.getSpeed();
            this.power = Math.round(this.ticker.getPowerPerTick());
            this.enabled = this.ticker.isEnabled();
            this.redstone = this.ticker.isRedstoneControl();
            this.powerOk = this.ticker.isPowerOk();
        }
        this.standardDetectAndSendChanges();
    }

    @Override
    public void receiveValue(String key, String value) {
        if ("enabled".equals(key)) {
            this.ticker.setEnabled(!this.ticker.isEnabled());
        } else if ("redstone".equals(key)) {
            this.ticker.setRedstoneControl(!this.ticker.isRedstoneControl());
        }
    }
}
