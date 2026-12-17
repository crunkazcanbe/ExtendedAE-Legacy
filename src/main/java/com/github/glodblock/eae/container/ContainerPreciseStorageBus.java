package com.github.glodblock.eae.container;

import appeng.container.implementations.ContainerStorageBus;
import appeng.container.slot.OptionalSlotFake;
import appeng.container.slot.SlotFake;
import appeng.container.slot.SlotRestrictedInput;
import com.github.glodblock.eae.common.parts.PartPreciseStorageBus;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.items.IItemHandler;

/** AE2's storage bus container, but the 63 config slots keep their amounts (scroll to change). */
public class ContainerPreciseStorageBus extends ContainerStorageBus {

    public ContainerPreciseStorageBus(InventoryPlayer ip, PartPreciseStorageBus te) {
        super(ip, te);
    }

    @Override
    protected int getHeight() {
        return 256;
    }

    @Override
    protected void setupConfig() {
        IItemHandler config = this.getUpgradeable().getInventoryByName("config");
        for (int y = 0; y < 7; y++) {
            for (int x = 0; x < 9; x++) {
                if (y < 2) {
                    this.addSlotToContainer(new SlotFake(config, y * 9 + x, 8 + x * 18, 32 + y * 18));
                } else {
                    this.addSlotToContainer(new OptionalSlotFake(config, this, y * 9 + x, 8, 32, x, y, y - 2));
                }
            }
        }
        IItemHandler upgrades = this.getUpgradeable().getInventoryByName("upgrades");
        for (int i = 0; i < upgrades.getSlots(); i++) {
            this.addSlotToContainer(new SlotRestrictedInput(SlotRestrictedInput.PlacableItemType.UPGRADES, upgrades, i, 187, 8 + 18 * i,
                    this.getInventoryPlayer()).setNotDraggable());
        }
    }
}
