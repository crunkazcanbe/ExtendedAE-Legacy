package com.github.glodblock.eae.register;

import com.github.glodblock.eae.common.item.ItemEntitySpeedCard;

import appeng.block.AEBaseTileBlock;
import appeng.client.render.model.AutoRotatingModel;
import com.github.glodblock.eae.ExtendedAE;
import com.github.glodblock.eae.client.render.TESRExCharger;
import com.github.glodblock.eae.common.tile.TileExCharger;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.commons.lang3.tuple.Pair;

public class ClientRegister extends ServerRegister {

    @SubscribeEvent
    public void onRegisterModels(ModelRegistryEvent event) {
        for (Pair<String, Block> entry : blocks) {
            registerModel(entry.getLeft(), Item.getItemFromBlock(entry.getRight()));
        }
        for (Pair<String, Item> entry : items) {
            registerModel(entry.getLeft(), entry.getRight());
        }
        ClientRegistry.bindTileEntitySpecialRenderer(TileExCharger.class, new TESRExCharger());
    }

    /**
     * AE2 blocks store their facing in an unlisted property, so the baked model has to be wrapped to
     * rotate with the tile. AE2 does this through its own feature registry, which we don't use.
     */
    @SubscribeEvent
    public void onModelBake(ModelBakeEvent event) {
        for (Pair<String, Block> entry : blocks) {
            if (!(entry.getRight() instanceof AEBaseTileBlock)) {
                continue;
            }
            ModelResourceLocation key = new ModelResourceLocation(ExtendedAE.id(entry.getLeft()), "normal");
            IBakedModel baked = event.getModelRegistry().getObject(key);
            if (baked != null && !(baked instanceof AutoRotatingModel)) {
                event.getModelRegistry().putObject(key, new AutoRotatingModel(baked));
            }
        }
    }

    private static void registerModel(String key, Item item) {
        if (item instanceof ItemEntitySpeedCard) {
            for (int i = 0; i < ItemEntitySpeedCard.MULT.length; i++) {
                ModelLoader.setCustomModelResourceLocation(item, i, new ModelResourceLocation(ExtendedAE.id(key + "_x" + ItemEntitySpeedCard.MULT[i]), "inventory"));
            }
            return;
        }
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(ExtendedAE.id(key), "inventory"));
    }

}
