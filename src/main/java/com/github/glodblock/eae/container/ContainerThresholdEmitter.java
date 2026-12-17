package com.github.glodblock.eae.container;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.container.guisync.GuiSync;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.container.slot.SlotFakeTypeOnly;
import appeng.container.slot.SlotRestrictedInput;
import appeng.util.Platform;
import com.github.glodblock.eae.common.parts.PartThresholdLevelEmitter;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.items.IItemHandler;

/** Threshold level emitter: one config slot, upper/lower values, emitter mode, fuzzy card. */
public class ContainerThresholdEmitter extends ContainerUpgradeable implements IValueReceiver {

    @GuiSync(20)
    public long upper = 0;
    @GuiSync(21)
    public long lower = 0;
    @GuiSync(22)
    public RedstoneMode emitterMode = RedstoneMode.HIGH_SIGNAL;

    private final PartThresholdLevelEmitter emitter;

    public ContainerThresholdEmitter(InventoryPlayer ip, PartThresholdLevelEmitter te) {
        super(ip, te);
        this.emitter = te;
    }

    @Override
    protected int getHeight() {
        return 186;
    }

    @Override
    public int availableUpgrades() {
        return 1;
    }

    @Override
    protected void setupConfig() {
        IItemHandler upgrades = this.getUpgradeable().getInventoryByName("upgrades");
        this.addSlotToContainer(new SlotRestrictedInput(SlotRestrictedInput.PlacableItemType.UPGRADES, upgrades, 0, 187, 8,
                this.getInventoryPlayer()).setNotDraggable());
        this.addSlotToContainer(new SlotFakeTypeOnly(this.getUpgradeable().getInventoryByName("config"), 0, 137, 47));
    }

    @Override
    public void detectAndSendChanges() {
        if (Platform.isServer()) {
            this.upper = this.emitter.getUpper();
            this.lower = this.emitter.getLower();
            this.emitterMode = (RedstoneMode) this.getUpgradeable().getConfigManager().getSetting(Settings.REDSTONE_EMITTER);
        }
        super.detectAndSendChanges();
    }

    @Override
    public void receiveValue(String key, String value) {
        long v;
        try {
            v = Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return;
        }
        if (key.equals("upper")) {
            this.emitter.setThresholds(v, this.emitter.getLower());
        } else if (key.equals("lower")) {
            this.emitter.setThresholds(this.emitter.getUpper(), v);
        }
    }

    @Override
    protected void loadSettingsFromHost(appeng.api.util.IConfigManager cm) {
        SafeSettings.load(this, cm);
    }
}
