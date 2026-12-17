package com.github.glodblock.eae.client.gui;

import appeng.client.gui.implementations.GuiUpgradeable;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.core.localization.GuiText;
import com.github.glodblock.eae.ExtendedAE;
import com.github.glodblock.eae.network.EAENetwork;
import com.github.glodblock.eae.network.PacketValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

/**
 * Base for GUIs drawn on ExtendedAE's own GUI textures (176 wide). AE2 1.12 draws the upgrade
 * column and toolbox from the same texture; EAE's textures don't have them, so they are drawn
 * here in the same palette, with slot squares copied from the texture's own player inventory.
 */
public abstract class GuiEAEBase extends GuiUpgradeable {

    static final int BG = 0xFFCBCCD4;
    static final int EDGE = 0xFF413F54;
    static final int LIGHT = 0xFFF2F2F2;
    static final int SHADOW = 0xFF878FA5;
    static final int TEXT = 0x404040;

    private final String texture;

    protected GuiEAEBase(ContainerUpgradeable c, String texture, int height) {
        super(c);
        this.texture = texture;
        this.ySize = height;
    }

    protected abstract String titleKey();

    protected static void send(String key, String value) {
        EAENetwork.CHANNEL.sendToServer(new PacketValue(key, value));
    }

    @Override
    public void drawFG(int offsetX, int offsetY, int mouseX, int mouseY) {
        this.fontRenderer.drawString(this.getGuiDisplayName(I18n.format(this.titleKey())), 8, 6, TEXT);
        this.fontRenderer.drawString(GuiText.inventory.getLocal(), 8, this.ySize - 96 + 3, TEXT);
        this.updateButtons();
    }

    /** Called every frame from drawFG to set button states from the container. */
    protected void updateButtons() {
        if (this.redstoneMode != null) {
            this.redstoneMode.set(this.cvb.getRedStoneMode());
        }
        if (this.fuzzyMode != null) {
            this.fuzzyMode.set(this.cvb.getFuzzyMode());
        }
        if (this.craftMode != null) {
            this.craftMode.set(this.cvb.getCraftingMode());
        }
        if (this.schedulingMode != null) {
            this.schedulingMode.set(this.cvb.getSchedulingMode());
        }
    }

    @Override
    public void drawBG(int offsetX, int offsetY, int mouseX, int mouseY) {
        this.handleButtonVisibility();
        this.mc.getTextureManager().bindTexture(ExtendedAE.id("textures/guis/" + this.texture + ".png"));
        this.drawTexturedModalRect(offsetX, offsetY, 0, 0, 176, this.ySize);
        int ups = this.cvb.availableUpgrades();
        if (ups > 0) {
            this.panel(offsetX + 179, offsetY, 32, 14 + ups * 18);
            for (int i = 0; i < ups; i++) {
                this.slot(offsetX + 186, offsetY + 7 + i * 18);
            }
        }
        if (this.hasToolbox()) {
            int ty = offsetY + this.ySize - 90;
            this.panel(offsetX + 179, ty, 68, 68);
            for (int v = 0; v < 3; v++) {
                for (int u = 0; u < 3; u++) {
                    this.slot(offsetX + 185 + u * 18, ty + 7 + v * 18);
                }
            }
        }
    }

    /** Small (75%) helper text, like the original's hint lines. */
    protected void smallText(String text, int x, int y) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(0.75f, 0.75f, 1);
        this.fontRenderer.drawString(text, 0, 0, TEXT);
        GlStateManager.popMatrix();
    }

    /** Raised panel in EAE colours. */
    protected void panel(int x, int y, int w, int h) {
        Gui.drawRect(x, y, x + w, y + h, EDGE);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, LIGHT);
        Gui.drawRect(x + 2, y + 2, x + w - 1, y + h - 1, SHADOW);
        Gui.drawRect(x + 2, y + 2, x + w - 3, y + h - 3, BG);
        GlStateManager.color(1, 1, 1, 1);
    }

    /** One 18x18 slot square, copied from the first player-inventory slot of the bound texture. */
    protected void slot(int x, int y) {
        this.mc.getTextureManager().bindTexture(ExtendedAE.id("textures/guis/" + this.texture + ".png"));
        this.drawTexturedModalRect(x, y, 7, this.ySize - 83, 18, 18);
    }
}
