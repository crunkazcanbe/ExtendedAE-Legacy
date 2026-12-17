package com.github.glodblock.eae.client.gui;

import com.github.glodblock.eae.container.ContainerAmountBus;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

/**
 * ME Precise / Threshold Export Bus, on EAE's grid texture: one row of 9 amount slots
 * (scroll = +-1, Ctrl+scroll = x2 / /2). Side buttons are AE2's bus buttons; the threshold
 * bus adds EAE's above/below mode button.
 */
public class GuiAmountBus extends GuiEAEBase {

    private final ContainerAmountBus con;
    private final boolean threshold;
    private EAEIconButton mode;

    public GuiAmountBus(ContainerAmountBus c, boolean threshold) {
        super(c, "precise_storage_bus", 256);
        this.con = c;
        this.threshold = threshold;
    }

    @Override
    protected String titleKey() {
        return this.threshold ? "gui.extendedae.threshold_export_bus" : "gui.extendedae.precise_export_bus";
    }

    @Override
    protected void addButtons() {
        super.addButtons();
        if (this.threshold) {
            // EAE puts the mode button first in the side toolbar
            for (net.minecraft.client.gui.GuiButton b : this.buttonList) {
                b.y += 20;
            }
            this.mode = new EAEIconButton(this.guiLeft - 18, this.guiTop + 8, () -> this.con.lowerMode ? 16 : 0, 32,
                    () -> I18n.format(this.con.lowerMode ? "gui.extendedae.threshold_export_bus.lower" : "gui.extendedae.threshold_export_bus.greater"));
            this.buttonList.add(this.mode);
        }
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(offsetX, offsetY, mouseX, mouseY);
        this.smallText(I18n.format("gui.extendedae.precise_storage_bus.hint"), 10, 18);
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        super.actionPerformed(btn);
        if (btn == this.mode) {
            send("lowerMode", String.valueOf(!this.con.lowerMode));
        }
    }
}
