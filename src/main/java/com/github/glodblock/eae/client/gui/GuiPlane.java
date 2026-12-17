package com.github.glodblock.eae.client.gui;

import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.client.gui.implementations.GuiUpgradeable;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.core.localization.GuiText;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketConfigButton;
import com.github.glodblock.eae.container.ContainerPlane;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/** AE2's formation plane GUI (storage bus background), titled for our planes; no priority tab. */
public class GuiPlane extends GuiUpgradeable {

    private final ContainerPlane con;
    private final String title;
    private GuiImgButton placeMode;

    public GuiPlane(ContainerPlane c, String titleKey) {
        super(c);
        this.con = c;
        this.title = titleKey;
        this.ySize = 251;
    }

    @Override
    protected void addButtons() {
        if (this.con.hasPlaceMode()) {
            this.buttonList.add(this.placeMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 28, Settings.PLACE_BLOCK, YesNo.YES));
        }
        this.buttonList.add(this.fuzzyMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 48, Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL));
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        this.fontRenderer.drawString(this.getGuiDisplayName(I18n.format(this.title)), 8, 6, 4210752);
        this.fontRenderer.drawString(GuiText.inventory.getLocal(), 8, this.ySize - 96 + 3, 4210752);
        this.fuzzyMode.set(this.cvb.getFuzzyMode());
        if (this.placeMode != null) {
            this.placeMode.set(this.con.placeMode);
        }
    }

    @Override
    protected String getBackground() {
        return "guis/storagebus.png";
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        super.actionPerformed(btn);
        if (btn == this.placeMode) {
            NetworkHandler.instance().sendToServer(new PacketConfigButton(Settings.PLACE_BLOCK, Mouse.isButtonDown(1)));
        }
    }
}
