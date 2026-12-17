package com.github.glodblock.eae.client.gui;

import appeng.client.gui.AEBaseGui;
import com.github.glodblock.eae.container.ContainerWirelessHub;
import com.github.glodblock.eae.network.EAENetwork;
import com.github.glodblock.eae.network.PacketValue;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import java.util.Collections;
import java.util.List;

/**
 * ME Wireless Hub GUI like ExtendedAE's: power, channels, 8 ports in two columns, each a
 * locate button (tooltip = position), the linked block's icon and an X to disconnect.
 */
public class GuiWirelessHub extends AEBaseGui {

    private final ContainerWirelessHub con;

    public GuiWirelessHub(ContainerWirelessHub c) {
        super(c);
        this.con = c;
        this.xSize = 176;
        this.ySize = 130;
    }

    private int portX(int i) {
        return 14 + (i % 2) * 84;
    }

    private int portY(int i) {
        return 44 + (i / 2) * 20;
    }

    @Override
    public void drawBG(int ox, int oy, int mx, int my) {
        Gui.drawRect(ox, oy, ox + this.xSize, oy + this.ySize, GuiEAEBase.EDGE);
        Gui.drawRect(ox + 1, oy + 1, ox + this.xSize - 1, oy + this.ySize - 1, GuiEAEBase.BG);
        for (int i = 0; i < 8; i++) {
            int x = ox + this.portX(i);
            int y = oy + this.portY(i);
            for (int b = 0; b < 3; b++) {
                int bx = x + b * 19;
                Gui.drawRect(bx, y, bx + 18, y + 18, GuiEAEBase.EDGE);
                Gui.drawRect(bx + 1, y + 1, bx + 17, y + 17, b == 1 ? GuiEAEBase.SHADOW : GuiEAEBase.LIGHT);
            }
        }
    }

    @Override
    public void drawFG(int ox, int oy, int mx, int my) {
        this.fontRenderer.drawString(I18n.format("tile.extendedae:wireless_hub.name"), 8, 6, GuiEAEBase.TEXT);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.wireless.power", String.format("%.2f", this.con.power100 / 100.0)), 8, 18, GuiEAEBase.TEXT);
        this.fontRenderer.drawString(I18n.format("gui.extendedae.wireless.channels", this.con.channels), 8, 30, GuiEAEBase.TEXT);
        List<BlockPos> links = this.con.hub.getLinks();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < 8; i++) {
            int x = this.portX(i);
            int y = this.portY(i);
            this.fontRenderer.drawString("⌖", x + 6, y + 5, i < links.size() ? 0x3070FF : 0x808080);
            this.fontRenderer.drawString("x", x + 38 + 6, y + 5, i < links.size() ? 0xC03030 : 0x808080);
            if (i < links.size()) {
                IBlockState st = this.mc.world.getBlockState(links.get(i));
                ItemStack icon = st.getBlock().getPickBlock(st, null, this.mc.world, links.get(i), this.mc.player);
                this.itemRender.renderItemIntoGUI(icon, x + 20, y + 1);
            }
        }
        RenderHelper.disableStandardItemLighting();
        int rx = mx - this.guiLeft;
        int ry = my - this.guiTop;
        for (int i = 0; i < links.size(); i++) {
            if (this.in(rx, ry, this.portX(i), this.portY(i)) || this.in(rx, ry, this.portX(i) + 19, this.portY(i))) {
                BlockPos p = links.get(i);
                this.drawHoveringText(Collections.singletonList(I18n.format("gui.extendedae.wireless.port", p.getX(), p.getY(), p.getZ())), rx, ry);
            } else if (this.in(rx, ry, this.portX(i) + 38, this.portY(i))) {
                this.drawHoveringText(Collections.singletonList(I18n.format("gui.extendedae.wireless.disconnect")), rx, ry);
            }
        }
    }

    private boolean in(int rx, int ry, int x, int y) {
        return rx >= x && rx < x + 18 && ry >= y && ry < y + 18;
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws java.io.IOException {
        int rx = mx - this.guiLeft;
        int ry = my - this.guiTop;
        for (int i = 0; i < this.con.hub.getLinks().size(); i++) {
            if (this.in(rx, ry, this.portX(i) + 38, this.portY(i))) {
                EAENetwork.CHANNEL.sendToServer(new PacketValue("unlink", String.valueOf(i)));
                return;
            }
        }
        super.mouseClicked(mx, my, button);
    }
}
