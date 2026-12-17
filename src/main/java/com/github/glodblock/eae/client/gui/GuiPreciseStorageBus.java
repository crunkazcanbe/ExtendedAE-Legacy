package com.github.glodblock.eae.client.gui;

import appeng.api.config.AccessRestriction;
import appeng.api.config.ActionItems;
import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.config.StorageFilter;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.client.gui.widgets.GuiTabButton;
import appeng.container.slot.OptionalSlotFake;
import appeng.core.localization.GuiText;
import appeng.core.sync.GuiBridge;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketConfigButton;
import appeng.core.sync.packets.PacketSwitchGuis;
import appeng.core.sync.packets.PacketValueConfig;
import com.github.glodblock.eae.container.ContainerPreciseStorageBus;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/** ME Precise Storage Bus: storage bus GUI whose config slots show/keep amounts. */
public class GuiPreciseStorageBus extends GuiEAEBase {

    private final ContainerPreciseStorageBus con;
    private GuiImgButton rwMode;
    private GuiImgButton storageFilter;
    private GuiImgButton partition;
    private GuiImgButton clear;
    private GuiTabButton priority;

    public GuiPreciseStorageBus(ContainerPreciseStorageBus c) {
        super(c, "precise_storage_bus", 256);
        this.con = c;
    }

    @Override
    protected String titleKey() {
        return "gui.extendedae.precise_storage_bus";
    }

    @Override
    protected void addButtons() {
        this.buttonList.add(this.clear = new GuiImgButton(this.guiLeft - 18, this.guiTop + 8, Settings.ACTIONS, ActionItems.CLOSE));
        this.buttonList.add(this.partition = new GuiImgButton(this.guiLeft - 18, this.guiTop + 28, Settings.ACTIONS, ActionItems.WRENCH));
        this.buttonList.add(this.rwMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 48, Settings.ACCESS, AccessRestriction.READ_WRITE));
        this.buttonList.add(this.storageFilter = new GuiImgButton(this.guiLeft - 18, this.guiTop + 68, Settings.STORAGE_FILTER, StorageFilter.EXTRACTABLE_ONLY));
        this.buttonList.add(this.fuzzyMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 88, Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL));
        this.buttonList.add(this.priority = new GuiTabButton(this.guiLeft + 154, this.guiTop, 66, GuiText.Priority.getLocal(), this.itemRender));
    }

    @Override
    protected void updateButtons() {
        if (this.fuzzyMode != null) {
            this.fuzzyMode.set(this.con.getFuzzyMode());
        }
        this.rwMode.set(this.con.getReadWriteMode());
        this.storageFilter.set(this.con.getStorageFilter());
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(offsetX, offsetY, mouseX, mouseY);
        this.smallText(I18n.format("gui.extendedae.precise_storage_bus.hint"), 10, 18);
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawBG(offsetX, offsetY, mouseX, mouseY);
        // rows 3-7 only exist with capacity cards; EAE draws their slot squares on demand
        for (Slot s : this.inventorySlots.inventorySlots) {
            if (s instanceof OptionalSlotFake && ((OptionalSlotFake) s).isSlotEnabled()) {
                this.slot(offsetX + s.xPos - 1, offsetY + s.yPos - 1);
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        super.actionPerformed(btn);
        boolean back = Mouse.isButtonDown(1);
        if (btn == this.partition) {
            NetworkHandler.instance().sendToServer(new PacketValueConfig("StorageBus.Action", "Partition"));
        } else if (btn == this.clear) {
            NetworkHandler.instance().sendToServer(new PacketValueConfig("StorageBus.Action", "Clear"));
        } else if (btn == this.priority) {
            NetworkHandler.instance().sendToServer(new PacketSwitchGuis(GuiBridge.GUI_PRIORITY));
        } else if (btn == this.rwMode) {
            NetworkHandler.instance().sendToServer(new PacketConfigButton(Settings.ACCESS, back));
        } else if (btn == this.storageFilter) {
            NetworkHandler.instance().sendToServer(new PacketConfigButton(Settings.STORAGE_FILTER, back));
        }
    }
}
