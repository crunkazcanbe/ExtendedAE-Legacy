package com.github.glodblock.eae.client.render;

import com.github.glodblock.eae.common.tile.TileExCharger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Floats the four charging stacks inside the block, laid out in a 2x2 grid.
 */
@SideOnly(Side.CLIENT)
public class TESRExCharger extends TileEntitySpecialRenderer<TileExCharger> {

    // 2x2 grid offsets from the block centre, in block units
    private static final double[][] OFFSETS = {
            { -0.18, 0, -0.18 },
            {  0.18, 0, -0.18 },
            { -0.18, 0,  0.18 },
            {  0.18, 0,  0.18 },
    };

    @Override
    public void render(TileExCharger tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (tile == null) {
            return;
        }
        for (int slot = 0; slot < TileExCharger.SLOTS && slot < OFFSETS.length; slot++) {
            ItemStack stack = tile.getInternalInventory().getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5 + OFFSETS[slot][0], y + 0.4 + OFFSETS[slot][1], z + 0.5 + OFFSETS[slot][2]);
            GlStateManager.scale(0.5f, 0.5f, 0.5f);
            GlStateManager.enableRescaleNormal();
            Minecraft.getMinecraft().getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.FIXED);
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
        }
    }
}
