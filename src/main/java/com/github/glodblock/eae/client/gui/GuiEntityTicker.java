package com.github.glodblock.eae.client.gui;

import com.github.glodblock.eae.container.ContainerEntityTicker;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

/** Entity Speed Ticker: speed, power per tick, warnings, accelerate + redstone toggles. */
public class GuiEntityTicker extends GuiEAEBase {

    private final ContainerEntityTicker con;
    private GuiButton enable;
    private GuiButton redstone;

    public GuiEntityTicker(ContainerEntityTicker c) {
        super(c, "entity_speed_ticker", 186);
        this.con = c;
    }

    @Override
    protected String titleKey() {
        return "item.extendedae:entity_speed_ticker.name";
    }

    @Override
    protected void addButtons() {
        this.buttonList.add(this.enable = new GuiButton(1, this.guiLeft + 8, this.guiTop + 62, 78, 20, ""));
        this.buttonList.add(this.redstone = new GuiButton(2, this.guiLeft + 90, this.guiTop + 62, 78, 20, ""));
    }

    @Override
    protected void updateButtons() {
        this.enable.displayString = I18n.format(this.con.enabled ? "gui.extendedae.ticker.on" : "gui.extendedae.ticker.off");
        this.redstone.displayString = I18n.format(this.con.redstone ? "gui.extendedae.ticker.rs_on" : "gui.extendedae.ticker.rs_off");
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(offsetX, offsetY, mouseX, mouseY);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.ticker.speed", this.con.speed <= 1 ? 1 : this.con.speed), 8, 20, TEXT);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.ticker.power", this.con.power), 8, 32, TEXT);
        if (!this.con.enabled) {
            this.fontRenderer.drawString(I18n.format("gui.extendedae.ticker.disabled"), 8, 46, 0xC02020);
        } else if (!this.con.powerOk) {
            this.fontRenderer.drawString(I18n.format("gui.extendedae.ticker.no_power"), 8, 46, 0xC02020);
        } else if (this.con.speed <= 1) {
            this.smallText(I18n.format("gui.extendedae.ticker.need_card"), 8, 48);
        }
    }

    /** 8 card slots as 2 columns of 4 so they clear the network-tool toolbox. */
    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawBG(offsetX, offsetY, mouseX, mouseY);
        this.panel(offsetX + 179, offsetY, 50, 14 + 4 * 18);
        for (int i = 0; i < 8; i++) {
            this.slot(offsetX + 186 + (i / 4) * 18, offsetY + 7 + (i % 4) * 18);
        }
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        if (btn == this.enable) {
            send("enabled", "");
        } else if (btn == this.redstone) {
            send("redstone", "");
        } else {
            super.actionPerformed(btn);
        }
    }
}
