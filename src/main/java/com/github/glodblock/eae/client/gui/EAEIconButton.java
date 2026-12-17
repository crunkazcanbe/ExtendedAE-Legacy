package com.github.glodblock.eae.client.gui;

import appeng.client.gui.widgets.ITooltip;
import com.github.glodblock.eae.ExtendedAE;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** AE2-style 16x16 side button showing an icon from ExtendedAE's nicons.png (64x64 atlas). */
public class EAEIconButton extends GuiButton implements ITooltip {

    private static final ResourceLocation STATES = new ResourceLocation("appliedenergistics2", "textures/guis/states.png");
    private static final ResourceLocation ICONS = ExtendedAE.id("textures/guis/nicons.png");

    private final IntSupplier iconU;
    private final int iconV;
    private final Supplier<String> tooltip;

    public EAEIconButton(int x, int y, IntSupplier iconU, int iconV, Supplier<String> tooltip) {
        super(0, x, y, 16, 16, "");
        this.iconU = iconU;
        this.iconV = iconV;
        this.tooltip = tooltip;
    }

    @Override
    public void drawButton(Minecraft mc, int mx, int my, float pt) {
        if (!this.visible) {
            return;
        }
        this.hovered = mx >= this.x && my >= this.y && mx < this.x + this.width && my < this.y + this.height;
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(STATES);
        this.drawTexturedModalRect(this.x, this.y, 240, 240, 16, 16);
        mc.getTextureManager().bindTexture(ICONS);
        drawModalRectWithCustomSizedTexture(this.x, this.y, this.iconU.getAsInt(), this.iconV, 16, 16, 64, 64);
    }

    @Override
    public String getMessage() {
        return this.tooltip.get();
    }

    @Override
    public int xPos() {
        return this.x;
    }

    @Override
    public int yPos() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return 16;
    }

    @Override
    public int getHeight() {
        return 16;
    }

    @Override
    public boolean isVisible() {
        return this.visible;
    }
}
