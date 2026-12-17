package com.github.glodblock.eae.common;

import com.github.glodblock.eae.EAETags;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
@Config(modid = EAETags.MOD_ID, name = EAETags.MOD_ID)
public class EAEConfig {

    @SubscribeEvent
    public static void onConfigChangedEvent(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.getModID().equals(EAETags.MOD_ID)) {
            ConfigManager.sync(EAETags.MOD_ID, Config.Type.INSTANCE);
        }
    }

    @Config.Comment({
            "ME Infinity Cell Supported Item List",
            "Format: \"<modid>:<name>:<metadata>\", where metadata is optional by default.",
            "For example: \"minecraft:cobblestone\" or \"appliedenergistics2:part:36\" (metadata)."})
    @Config.Name("Item IDs")
    @Config.RequiresMcRestart
    public static String[] infItem = new String[] {"minecraft:cobblestone"};

    @Config.Comment({
            "ME Infinity Cell Supported Fluid List",
            "Use fluid name as id by default, for example: \"water\" or \"soldering_alloy\"."})
    @Config.Name("Fluid IDs")
    @Config.RequiresMcRestart
    public static String[] infFluid = new String[] {"water"};

    @Config.Comment({
            "How much faster the accelerated import/export buses are than a normal bus",
            "at the same speed-card level. 8 matches upstream ExtendedAE."})
    @Config.Name("Accelerated Bus Multiplier")
    @Config.RangeInt(min = 1, max = 64)
    @Config.RequiresMcRestart
    public static int busMultiplier = 8;


    @Config.Comment("Max distance (blocks) between two linked ME Wireless Connectors / Hubs.")
    @Config.Name("Wireless Connector Range")
    @Config.RangeDouble(min = 1, max = 100000)
    public static double wirelessRange = 1000;

    @Config.Comment("Multiplier on the wireless connector power cost max(1, d*ln d) AE/t.")
    @Config.Name("Wireless Connector Power Multiplier")
    @Config.RangeDouble(min = 0, max = 1000)
    public static double wirelessPowerMultiplier = 1;

    @Config.Comment({
            "Devices the ME Packing Tape can pack (sneak + right-click), keeping settings and contents.",
            "Blocks: \"modid:block\". AE2 parts (cable-mounted): \"modid:item@meta\"."})
    @Config.Name("Packing Tape Devices")
    public static String[] packable = new String[] {
            "appliedenergistics2:interface", "appliedenergistics2:fluid_interface", "appliedenergistics2:drive",
            "appliedenergistics2:chest", "appliedenergistics2:molecular_assembler",
            "appliedenergistics2:part@440", "appliedenergistics2:part@441"};


    @Config.Comment("Entity Speed Ticker base power (AE per game tick); x2 costs 4x this, more cards cost much more.")
    @Config.Name("Entity Speed Ticker Base Cost")
    @Config.RangeInt(min = 0, max = 1000000)
    public static int tickerCost = 512;

    @Config.Comment("Blocks the Entity Speed Ticker will not accelerate (\"modid:block\").")
    @Config.Name("Entity Speed Ticker Blacklist")
    public static String[] tickerBlacklist = new String[] {};

}
