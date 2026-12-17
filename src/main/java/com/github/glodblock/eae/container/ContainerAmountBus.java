package com.github.glodblock.eae.container;

import appeng.container.guisync.GuiSync;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.container.slot.OptionalSlotFake;
import appeng.container.slot.SlotFake;
import appeng.util.Platform;
import com.github.glodblock.eae.common.parts.PartAmountExportBus;
import com.github.glodblock.eae.common.parts.PartThresholdExportBus;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.items.IItemHandler;

/** AE2's export bus container with amount-keeping config slots (precise/threshold export bus). */
public class ContainerAmountBus extends ContainerUpgradeable implements IValueReceiver {

    @GuiSync(20)
    public boolean lowerMode = false;

    private final PartAmountExportBus bus;

    public ContainerAmountBus(InventoryPlayer ip, PartAmountExportBus te) {
        super(ip, te);
        this.bus = te;
    }

    @Override
    protected int getHeight() {
        return 256;
    }

    /** EAE layout: the 9 config slots in one row; slots 2-5 need one capacity card, 6-9 two. */
    @Override
    protected void setupConfig() {
        this.setupUpgrades();
        IItemHandler inv = this.getUpgradeable().getInventoryByName("config");
        this.addSlotToContainer(new SlotFake(inv, 0, 8, 32));
        for (int i = 1; i < 9; i++) {
            this.addSlotToContainer(new OptionalSlotFake(inv, this, i, 8, 32, i, 0, i < 5 ? 1 : 2));
        }
    }

    @Override
    public void detectAndSendChanges() {
        if (Platform.isServer() && this.bus instanceof PartThresholdExportBus) {
            this.lowerMode = ((PartThresholdExportBus) this.bus).isLowerMode();
        }
        super.detectAndSendChanges();
    }

    @Override
    public void receiveValue(String key, String value) {
        if (key.equals("lowerMode") && this.bus instanceof PartThresholdExportBus) {
            ((PartThresholdExportBus) this.bus).setLowerMode(Boolean.parseBoolean(value));
        }
    }
}
