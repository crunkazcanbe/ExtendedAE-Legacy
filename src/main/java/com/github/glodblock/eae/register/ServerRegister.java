package com.github.glodblock.eae.register;

import appeng.block.AEBaseItemBlock;
import appeng.block.AEBaseTileBlock;
import appeng.core.features.ActivityState;
import appeng.core.features.BlockStackSrc;
import appeng.tile.AEBaseTile;
import com.github.glodblock.eae.EAETags;
import com.github.glodblock.eae.ExtendedAE;
import com.github.glodblock.eae.common.EAEItemAndBlock;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ServerRegister {

    protected final List<Pair<String, Block>> blocks = new ArrayList<>();
    protected final List<Pair<String, Item>> items = new ArrayList<>();
    /** Blocks whose ItemBlock isn't a plain AEBaseItemBlock (e.g. chargeable cells). */
    protected final Map<String, Function<Block, Item>> itemBlocks = new HashMap<>();

    public void block(String name, Block block) {
        blocks.add(Pair.of(name, block));
    }

    public void block(String name, Block block, Function<Block, Item> itemBlock) {
        blocks.add(Pair.of(name, block));
        itemBlocks.put(name, itemBlock);
    }

    public void item(String name, Item item) {
        items.add(Pair.of(name, item));
    }

    @SubscribeEvent
    public void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        for (Pair<String, Block> entry : blocks) {
            String key = entry.getLeft();
            Block block = entry.getRight();
            block.setRegistryName(key);
            block.setTranslationKey(EAETags.MOD_ID + ":" + key);
            block.setCreativeTab(EAEItemAndBlock.TAB);
            event.getRegistry().register(block);
            if (block instanceof AEBaseTileBlock) {
                GameRegistry.registerTileEntity(((AEBaseTileBlock) block).getTileEntityClass(), ExtendedAE.id(key));
            }
        }
    }

    @SubscribeEvent
    public void onRegisterItems(RegistryEvent.Register<Item> event) {
        for (Pair<String, Block> entry : blocks) {
            Function<Block, Item> factory = itemBlocks.get(entry.getLeft());
            Item item = factory != null ? factory.apply(entry.getRight()) : new AEBaseItemBlock(entry.getRight());
            event.getRegistry().register(initItem(entry.getLeft(), item));
        }
        for (Pair<String, Item> entry : items) {
            event.getRegistry().register(initItem(entry.getLeft(), entry.getRight()));
        }
    }

    private static Item initItem(String key, Item item) {
        item.setRegistryName(key);
        item.setTranslationKey(EAETags.MOD_ID + ":" + key);
        item.setCreativeTab(EAEItemAndBlock.TAB);
        return item;
    }

    public void onInit() {
        for (Pair<String, Block> entry : blocks) {
            Block block = ForgeRegistries.BLOCKS.getValue(ExtendedAE.id(entry.getKey()));
            if (block instanceof AEBaseTileBlock) {
                AEBaseTile.registerTileItem(((AEBaseTileBlock)block).getTileEntityClass(),
                        new BlockStackSrc(block, 0, ActivityState.Enabled));
            }
        }
    }

}
