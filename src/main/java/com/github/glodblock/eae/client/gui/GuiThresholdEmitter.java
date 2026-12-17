package com.github.glodblock.eae.client.gui;

import appeng.api.config.FuzzyMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketConfigButton;
import com.github.glodblock.eae.container.ContainerThresholdEmitter;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/** ME Threshold Level Emitter: upper and lower threshold fields + the watched item. */
public class GuiThresholdEmitter extends GuiEAEBase {

    private final ContainerThresholdEmitter con;
    private EAETextField upper;
    private EAETextField lower;
    private GuiImgButton emitterMode;
    private long syncedUpper = -1;
    private long syncedLower = -1;

    public GuiThresholdEmitter(ContainerThresholdEmitter c) {
        super(c, "threshold_level_emitter", 186);
        this.con = c;
    }

    @Override
    protected String titleKey() {
        return "gui.extendedae.threshold_level_emitter";
    }

    @Override
    protected void addButtons() {
        this.upper = new EAETextField(this.fontRenderer, this.guiLeft + 20, this.guiTop + 34, 83, 12).onChange(s -> sendNumber("upper", s));
        this.lower = new EAETextField(this.fontRenderer, this.guiLeft + 20, this.guiTop + 69, 83, 12).onChange(s -> sendNumber("lower", s));
        this.upper.setValidator(s -> s.matches("\\d{0,18}"));
        this.lower.setValidator(s -> s.matches("\\d{0,18}"));
        this.syncedUpper = -1;
        this.syncedLower = -1;
        this.buttonList.add(this.emitterMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 8, Settings.REDSTONE_EMITTER, RedstoneMode.LOW_SIGNAL));
        this.buttonList.add(this.fuzzyMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 28, Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL));
    }

    private static void sendNumber(String key, String s) {
        if (!s.isEmpty()) {
            send(key, s);
        }
    }

    @Override
    protected void updateButtons() {
        this.emitterMode.set(this.con.emitterMode);
        this.fuzzyMode.set(this.cvb.getFuzzyMode());
        if (this.con.upper != this.syncedUpper) {
            this.syncedUpper = this.con.upper;
            if (!this.upper.isFocused()) {
                this.upper.setText(String.valueOf(this.syncedUpper), true);
            }
        }
        if (this.con.lower != this.syncedLower) {
            this.syncedLower = this.con.lower;
            if (!this.lower.isFocused()) {
                this.lower.setText(String.valueOf(this.syncedLower), true);
            }
        }
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(offsetX, offsetY, mouseX, mouseY);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.threshold_level_emitter.upper"), 20, 23, TEXT);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.threshold_level_emitter.lower"), 20, 58, TEXT);
        if (this.con.lower > this.con.upper) {
            this.fontRenderer.drawString(I18n.format("gui.extendedae.threshold_level_emitter.invalid"), 20, 84, 0xB02020);
        }
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawBG(offsetX, offsetY, mouseX, mouseY);
        this.upper.drawTextBox();
        this.lower.drawTextBox();
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (!this.upper.textboxKeyTyped(c, key) && !this.lower.textboxKeyTyped(c, key)) {
            super.keyTyped(c, key);
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int btn) throws IOException {
        this.upper.setFocused(false);
        this.lower.setFocused(false);
        this.upper.mouseClicked(x, y, btn);
        this.lower.mouseClicked(x, y, btn);
        super.mouseClicked(x, y, btn);
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        super.actionPerformed(btn);
        if (btn == this.emitterMode) {
            NetworkHandler.instance().sendToServer(new PacketConfigButton(Settings.REDSTONE_EMITTER, Mouse.isButtonDown(1)));
        }
    }
}
