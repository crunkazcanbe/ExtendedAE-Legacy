package com.github.glodblock.eae.client.gui;

import appeng.api.config.AccessRestriction;
import appeng.api.config.ActionItems;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.StorageFilter;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.client.gui.widgets.GuiTabButton;
import appeng.core.localization.GuiText;
import appeng.core.sync.GuiBridge;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketConfigButton;
import appeng.core.sync.packets.PacketSwitchGuis;
import com.github.glodblock.eae.container.ContainerFilterBus;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.Locale;

/** ME Mod Storage Bus / ME Mod Export Bus: one mod-name field (Tab completes, right-click clears). */
public class GuiModBus extends GuiEAEBase {

    private final ContainerFilterBus con;
    private final boolean storage;
    private EAETextField field;
    private GuiImgButton rwMode;
    private GuiImgButton storageFilter;
    private GuiImgButton partition;
    private GuiTabButton priority;
    private String lastSync;

    public GuiModBus(ContainerFilterBus c, boolean storage) {
        super(c, "mod_storage_bus", 144);
        this.con = c;
        this.storage = storage;
    }

    @Override
    protected String titleKey() {
        return this.storage ? "gui.extendedae.mod_storage_bus" : "gui.extendedae.mod_export_bus";
    }

    @Override
    protected void addButtons() {
        this.field = new EAETextField(this.fontRenderer, this.guiLeft + 8, this.guiTop + 27, 120, 12)
                .placeholder(I18n.format("gui.extendedae.mod_storage_bus.tooltip"))
                .onChange(s -> send("filter0", s));
        this.lastSync = null;
        if (this.storage) {
            this.buttonList.add(this.priority = new GuiTabButton(this.guiLeft + 154, this.guiTop, 66, GuiText.Priority.getLocal(), this.itemRender));
            this.buttonList.add(this.partition = new GuiImgButton(this.guiLeft - 18, this.guiTop + 8, Settings.ACTIONS, ActionItems.WRENCH));
            this.buttonList.add(this.storageFilter = new GuiImgButton(this.guiLeft - 18, this.guiTop + 28, Settings.STORAGE_FILTER, StorageFilter.EXTRACTABLE_ONLY));
            this.buttonList.add(this.rwMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 48, Settings.ACCESS, AccessRestriction.READ_WRITE));
        } else {
            this.redstoneMode = new GuiImgButton(this.guiLeft - 18, this.guiTop + 8, Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
            this.buttonList.add(this.redstoneMode);
        }
    }

    @Override
    protected void updateButtons() {
        super.updateButtons();
        if (!this.con.filter0.equals(this.lastSync)) {
            this.lastSync = this.con.filter0;
            if (!this.field.isFocused() || this.field.getText().isEmpty()) {
                this.field.setText(this.lastSync, true);
            }
        }
        if (this.storage) {
            this.rwMode.set(this.con.rwMode);
            this.storageFilter.set(this.con.storageFilter);
        }
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(offsetX, offsetY, mouseX, mouseY);
        GlStateManager.pushMatrix();
        GlStateManager.translate(10, 17, 0);
        GlStateManager.scale(0.6f, 0.6f, 1);
        String line;
        if (this.storage) {
            line = this.con.attachedTo.isEmpty() ? I18n.format("gui.extendedae.unattached") : I18n.format("gui.extendedae.attached");
        } else {
            line = I18n.format("gui.extendedae.mod_bus.hint");
        }
        this.fontRenderer.drawString(line, 0, 0, TEXT);
        GlStateManager.popMatrix();
        String suggest = suggestion(this.field.getText());
        if (!suggest.isEmpty() && this.field.isFocused()) {
            this.fontRenderer.drawString(suggest, 8 + 3 + this.fontRenderer.getStringWidth(this.field.getText()), 29, 0xC8CAD8);
        }
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawBG(offsetX, offsetY, mouseX, mouseY);
        this.field.drawTextBox();
    }

    /** Rest of the first mod id that starts with the last word typed (Tab accepts it). */
    static String suggestion(String text) {
        String[] words = text.split("[,;\\s]+", -1);
        String last = words.length == 0 ? "" : words[words.length - 1].toLowerCase(Locale.ROOT);
        if (last.isEmpty()) {
            return "";
        }
        for (ModContainer mc : Loader.instance().getActiveModList()) {
            if (mc.getModId().startsWith(last) && !mc.getModId().equals(last)) {
                return mc.getModId().substring(last.length());
            }
        }
        return "";
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_TAB && this.field.isFocused()) {
            String s = suggestion(this.field.getText());
            if (!s.isEmpty()) {
                this.field.setText(this.field.getText() + s);
                return;
            }
        }
        if (!this.field.textboxKeyTyped(c, key)) {
            super.keyTyped(c, key);
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int btn) throws IOException {
        this.field.mouseClicked(x, y, btn);
        if (btn == 1 && this.field.isMouseIn(x, y)) {
            this.field.setText("");
        }
        super.mouseClicked(x, y, btn);
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        super.actionPerformed(btn);
        boolean back = Mouse.isButtonDown(1);
        if (btn == this.priority) {
            NetworkHandler.instance().sendToServer(new PacketSwitchGuis(GuiBridge.GUI_PRIORITY));
        } else if (btn == this.partition) {
            send("partition", "");
            this.field.setFocused(false);
        } else if (btn == this.rwMode) {
            NetworkHandler.instance().sendToServer(new PacketConfigButton(Settings.ACCESS, back));
        } else if (btn == this.storageFilter) {
            NetworkHandler.instance().sendToServer(new PacketConfigButton(Settings.STORAGE_FILTER, back));
        }
    }
}
