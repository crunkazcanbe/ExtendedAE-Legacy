package com.github.glodblock.eae.client.gui;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.client.gui.widgets.GuiImgButton;
import com.github.glodblock.eae.container.ContainerFilterBus;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

/** ME Tag Export Bus: whitelist + blacklist ore-dictionary expressions. */
public class GuiTagExportBus extends GuiEAEBase {

    private final ContainerFilterBus con;
    private final EAETextField[] fields = new EAETextField[2];
    private final String[] lastSync = new String[2];

    public GuiTagExportBus(ContainerFilterBus c) {
        super(c, "tag_storage_bus", 209);
        this.con = c;
    }

    @Override
    protected String titleKey() {
        return this.con.isTagInterface() ? "tile.extendedae:tag_inventory_interface.name" : "gui.extendedae.tag_export_bus";
    }

    @Override
    protected void addButtons() {
        this.fields[0] = new EAETextField(this.fontRenderer, this.guiLeft + 8, this.guiTop + 26, 160, 26)
                .placeholder(I18n.format("gui.extendedae.tag_storage_bus.whitelist.tooltip"))
                .onChange(s -> send("filter0", s));
        this.fields[1] = new EAETextField(this.fontRenderer, this.guiLeft + 8, this.guiTop + 66, 160, 26)
                .placeholder(I18n.format("gui.extendedae.tag_storage_bus.blacklist.tooltip"))
                .onChange(s -> send("filter1", s));
        this.lastSync[0] = null;
        this.lastSync[1] = null;
        if (!this.con.isTagInterface()) {
            this.redstoneMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 8, Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
            this.buttonList.add(this.redstoneMode);
        }
    }

    @Override
    protected void updateButtons() {
        super.updateButtons();
        String[] now = {this.con.filter0, this.con.filter1};
        for (int i = 0; i < 2; i++) {
            if (!now[i].equals(this.lastSync[i])) {
                this.lastSync[i] = now[i];
                if (!this.fields[i].isFocused() || this.fields[i].getText().isEmpty()) {
                    this.fields[i].setText(now[i], true);
                }
            }
        }
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(offsetX, offsetY, mouseX, mouseY);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.tag_storage_bus.whitelist"), 8, 54, TEXT);
        String b = I18n.format("gui.extendedae.tag_storage_bus.blacklist");
        this.fontRenderer.drawString(b, 168 - this.fontRenderer.getStringWidth(b), 94 - 38, TEXT);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.tag_storage_bus.desc.01"), 8, 94, TEXT);
        String r = I18n.format("gui.extendedae.tag_storage_bus.desc.02");
        this.fontRenderer.drawString(r, 168 - this.fontRenderer.getStringWidth(r), 94, TEXT);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.tag_storage_bus.desc.03"), 8, 104, TEXT);
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawBG(offsetX, offsetY, mouseX, mouseY);
        for (EAETextField f : this.fields) {
            f.drawTextBox();
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        for (EAETextField f : this.fields) {
            if (f.textboxKeyTyped(c, key)) {
                return;
            }
        }
        super.keyTyped(c, key);
    }

    @Override
    protected void mouseClicked(int x, int y, int btn) throws IOException {
        for (EAETextField f : this.fields) {
            f.setFocused(false);
            f.mouseClicked(x, y, btn);
            if (btn == 1 && f.isMouseIn(x, y)) {
                f.setText("");
            }
        }
        super.mouseClicked(x, y, btn);
    }
}
