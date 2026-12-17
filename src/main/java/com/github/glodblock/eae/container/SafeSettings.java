package com.github.glodblock.eae.container;

import appeng.api.config.FuzzyMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.util.IConfigManager;
import appeng.container.implementations.ContainerUpgradeable;

/** ContainerUpgradeable#loadSettingsFromHost, but skipping settings the host never registered. */
final class SafeSettings {

    private SafeSettings() {
    }

    static void load(ContainerUpgradeable c, IConfigManager cm) {
        if (cm.getSettings().contains(Settings.FUZZY_MODE)) {
            c.setFuzzyMode((FuzzyMode) cm.getSetting(Settings.FUZZY_MODE));
        }
        if (cm.getSettings().contains(Settings.REDSTONE_CONTROLLED)) {
            c.setRedStoneMode((RedstoneMode) cm.getSetting(Settings.REDSTONE_CONTROLLED));
        }
        if (cm.getSettings().contains(Settings.CRAFT_ONLY)) {
            c.setCraftingMode((YesNo) cm.getSetting(Settings.CRAFT_ONLY));
        }
    }
}
