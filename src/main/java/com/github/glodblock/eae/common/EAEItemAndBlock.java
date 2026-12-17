package com.github.glodblock.eae.common;

import com.github.glodblock.eae.common.item.ItemBlockExEnergyCell;
import com.github.glodblock.eae.EAETags;
import com.github.glodblock.eae.common.block.BlockExCharger;
import com.github.glodblock.eae.common.block.BlockExCraftingStorage;
import com.github.glodblock.eae.common.block.BlockEx1MCraftingStorage;
import com.github.glodblock.eae.common.block.BlockExEnergyCell;
import com.github.glodblock.eae.common.block.BlockExInscriber;
import com.github.glodblock.eae.common.item.InfinityCell;
import com.github.glodblock.eae.common.item.ItemExPart;
import com.github.glodblock.eae.common.parts.PartExExportBus;
import com.github.glodblock.eae.common.parts.PartActiveFormationPlane;
import com.github.glodblock.eae.common.parts.PartSmartAnnihilationPlane;
import com.github.glodblock.eae.common.block.BlockWireless;
import com.github.glodblock.eae.common.item.ItemWirelessTool;
import com.github.glodblock.eae.common.item.ItemPackingTape;
import com.github.glodblock.eae.common.item.ItemPackage;
import com.github.glodblock.eae.common.item.ItemIOBusUpgrade;
import com.github.glodblock.eae.common.item.ItemEntitySpeedCard;
import com.github.glodblock.eae.common.item.ItemMirrorBinder;
import com.github.glodblock.eae.common.parts.PartEntitySpeedTicker;
import com.github.glodblock.eae.common.block.BlockMirrorInterface;
import com.github.glodblock.eae.common.block.BlockTagInterface;
import com.github.glodblock.eae.common.parts.PartExImportBus;
import com.github.glodblock.eae.common.parts.PartModExportBus;
import com.github.glodblock.eae.common.parts.PartModStorageBus;
import com.github.glodblock.eae.common.parts.PartPreciseExportBus;
import com.github.glodblock.eae.common.parts.PartPreciseStorageBus;
import com.github.glodblock.eae.common.parts.PartTagExportBus;
import com.github.glodblock.eae.common.parts.PartThresholdExportBus;
import com.github.glodblock.eae.common.parts.PartThresholdLevelEmitter;
import appeng.api.config.Upgrades;
import com.github.glodblock.eae.ExtendedAE;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import com.github.glodblock.eae.register.ServerRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.jetbrains.annotations.NotNull;

public class EAEItemAndBlock {

    public static final CreativeTabs TAB = new CreativeTabs(EAETags.MOD_ID) {
        @Override
        public @NotNull ItemStack createIcon() {
            return new ItemStack(INFINITY_CELL);
        }
    };

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":infinity_cell")
    public static InfinityCell INFINITY_CELL;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_import_bus")
    public static ItemExPart<PartExImportBus> EX_IMPORT_BUS;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_export_bus")
    public static ItemExPart<PartExExportBus> EX_EXPORT_BUS;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_charger")
    public static BlockExCharger EX_CHARGER;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_crafting_storage")
    public static BlockExCraftingStorage EX_CRAFTING_STORAGE;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_crafting_storage_1m")
    public static BlockEx1MCraftingStorage EX_CRAFTING_STORAGE_1M;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_energy_cell")
    public static BlockExEnergyCell EX_ENERGY_CELL;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":ex_inscriber")
    public static BlockExInscriber EX_INSCRIBER;

    @GameRegistry.ObjectHolder(EAETags.MOD_ID + ":package")
    public static Item PACKAGE;

    public static void init(ServerRegister regHandler) {
        regHandler.block("ex_charger", new BlockExCharger());
        regHandler.block("ex_crafting_storage", new BlockExCraftingStorage());
        regHandler.block("ex_crafting_storage_1m", new BlockEx1MCraftingStorage());
        regHandler.block("ex_energy_cell", new BlockExEnergyCell(), ItemBlockExEnergyCell::new);
        regHandler.block("ex_inscriber", new BlockExInscriber());
        regHandler.item("infinity_cell", new InfinityCell());
        regHandler.item("ex_import_bus", new ItemExPart<>(PartExImportBus::new));
        regHandler.item("ex_export_bus", new ItemExPart<>(PartExExportBus::new));
        regHandler.item("mod_storage_bus", new ItemExPart<>(PartModStorageBus::new));
        regHandler.item("mod_export_bus", new ItemExPart<>(PartModExportBus::new));
        regHandler.item("tag_export_bus", new ItemExPart<>(PartTagExportBus::new));
        regHandler.item("precise_export_bus", new ItemExPart<>(PartPreciseExportBus::new));
        regHandler.item("precise_storage_bus", new ItemExPart<>(PartPreciseStorageBus::new));
        regHandler.item("threshold_export_bus", new ItemExPart<>(PartThresholdExportBus::new));
        regHandler.item("threshold_level_emitter", new ItemExPart<>(PartThresholdLevelEmitter::new));
        regHandler.item("active_formation_plane", new ItemExPart<>(PartActiveFormationPlane::new));
        regHandler.item("smart_annihilation_plane", new ItemExPart<>(PartSmartAnnihilationPlane::new));
        regHandler.block("wireless_connect", new BlockWireless(false));
        regHandler.block("wireless_hub", new BlockWireless(true));
        regHandler.item("wireless_tool", new ItemWirelessTool());
        regHandler.item("me_packing_tape", new ItemPackingTape());
        regHandler.item("package", new ItemPackage());
        regHandler.item("io_bus_upgrade", new ItemIOBusUpgrade());
        // ExtendedAE-Plus (own art)
        regHandler.item("entity_speed_ticker", new ItemExPart<>(PartEntitySpeedTicker::new));
        regHandler.item("entity_speed_card", new ItemEntitySpeedCard());
        regHandler.block("mirror_pattern_interface", new BlockMirrorInterface());
        regHandler.item("mirror_binding_tool", new ItemMirrorBinder());
        regHandler.block("tag_inventory_interface", new BlockTagInterface());
    }

    /** Upgrade cards each part accepts (AE2 only lets a card in if it is registered for that item). */
    public static void registerUpgrades() {
        String[] exports = {"ex_export_bus", "precise_export_bus", "threshold_export_bus"};
        for (String n : exports) {
            up(n, Upgrades.FUZZY, 1);
            up(n, Upgrades.REDSTONE, 1);
            up(n, Upgrades.CAPACITY, 2);
            up(n, Upgrades.SPEED, 4);
        }
        up("ex_export_bus", Upgrades.CRAFTING, 1);
        up("ex_import_bus", Upgrades.FUZZY, 1);
        up("ex_import_bus", Upgrades.REDSTONE, 1);
        up("ex_import_bus", Upgrades.CAPACITY, 2);
        up("ex_import_bus", Upgrades.SPEED, 4);
        for (String n : new String[] {"mod_export_bus", "tag_export_bus"}) {
            up(n, Upgrades.REDSTONE, 1);
            up(n, Upgrades.SPEED, 4);
        }
        up("mod_storage_bus", Upgrades.INVERTER, 1);
        up("mod_storage_bus", Upgrades.STICKY, 1);
        up("precise_storage_bus", Upgrades.CAPACITY, 5);
        up("precise_storage_bus", Upgrades.FUZZY, 1);
        up("precise_storage_bus", Upgrades.INVERTER, 1);
        up("precise_storage_bus", Upgrades.STICKY, 1);
        up("threshold_level_emitter", Upgrades.FUZZY, 1);
        for (String n : new String[] {"active_formation_plane", "smart_annihilation_plane"}) {
            up(n, Upgrades.CAPACITY, 5);
            up(n, Upgrades.FUZZY, 1);
            up(n, Upgrades.INVERTER, 1);
        }
        up("active_formation_plane", Upgrades.SPEED, 4);
    }

    private static void up(String name, Upgrades card, int max) {
        Item item = ForgeRegistries.ITEMS.getValue(ExtendedAE.id(name));
        if (item != null) {
            card.registerItem(new ItemStack(item), max);
        }
    }
}
