package com.github.glodblock.eae.container;

import appeng.api.AEApi;
import appeng.api.config.AccessRestriction;
import appeng.api.config.Settings;
import appeng.api.config.StorageFilter;
import appeng.api.implementations.IUpgradeableHost;
import appeng.api.parts.IPart;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.container.guisync.GuiSync;
import appeng.container.implementations.ContainerUpgradeable;
import appeng.container.slot.SlotRestrictedInput;
import appeng.me.storage.MEInventoryHandler;
import appeng.util.Platform;
import com.github.glodblock.eae.common.parts.IStringFilterHost;
import com.github.glodblock.eae.common.parts.PartModStorageBus;
import com.github.glodblock.eae.common.parts.PartTagExportBus;
import com.github.glodblock.eae.common.tile.TileTagInterface;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.IItemHandler;

import java.util.LinkedHashSet;
import java.util.Set;

/** Mod storage/export bus and tag export bus: text filter(s), upgrades, no config slots. */
public class ContainerFilterBus extends ContainerUpgradeable implements IValueReceiver {

    @GuiSync(20)
    public String filter0 = "";
    @GuiSync(21)
    public String filter1 = "";
    @GuiSync(22)
    public AccessRestriction rwMode = AccessRestriction.READ_WRITE;
    @GuiSync(23)
    public StorageFilter storageFilter = StorageFilter.EXTRACTABLE_ONLY;
    @GuiSync(24)
    public String attachedTo = "";

    private final IStringFilterHost host;

    public ContainerFilterBus(InventoryPlayer ip, IPart part) {
        this(ip, (IUpgradeableHost) part);
    }

    /** Also used by the Tag Inventory ME Interface block. */
    public ContainerFilterBus(InventoryPlayer ip, IUpgradeableHost host) {
        super(ip, host);
        this.host = (IStringFilterHost) host;
    }

    public boolean isTagInterface() {
        return this.getUpgradeable() instanceof TileTagInterface;
    }

    public boolean isStorageBus() {
        return this.getUpgradeable() instanceof PartModStorageBus;
    }

    @Override
    protected int getHeight() {
        return this.getUpgradeable() instanceof PartTagExportBus || this.isTagInterface() ? 209 : 144;
    }

    @Override
    public int availableUpgrades() {
        return this.getUpgradeable().getInventoryByName("upgrades").getSlots();
    }

    @Override
    protected void setupConfig() {
        IItemHandler upgrades = this.getUpgradeable().getInventoryByName("upgrades");
        for (int i = 0; i < upgrades.getSlots(); i++) {
            this.addSlotToContainer(new SlotRestrictedInput(SlotRestrictedInput.PlacableItemType.UPGRADES, upgrades, i, 187, 8 + 18 * i,
                    this.getInventoryPlayer()).setNotDraggable());
        }
    }

    @Override
    public void detectAndSendChanges() {
        if (Platform.isServer()) {
            this.filter0 = this.host.getFilter(0);
            this.filter1 = this.host.getFilter(1);
            if (this.isStorageBus()) {
                this.rwMode = (AccessRestriction) this.getUpgradeable().getConfigManager().getSetting(Settings.ACCESS);
                this.storageFilter = (StorageFilter) this.getUpgradeable().getConfigManager().getSetting(Settings.STORAGE_FILTER);
                MEInventoryHandler<IAEItemStack> h = ((PartModStorageBus) this.getUpgradeable()).getInternalHandler();
                this.attachedTo = h == null ? "" : "yes";
            }
        }
        super.detectAndSendChanges();
    }

    @Override
    public void receiveValue(String key, String value) {
        if (key.equals("filter0")) {
            this.host.setFilter(0, value);
        } else if (key.equals("filter1")) {
            this.host.setFilter(1, value);
        } else if (key.equals("partition") && this.isStorageBus()) {
            this.host.setFilter(0, this.modsInTarget());
        }
    }

    /** Mod ids of everything in the attached inventory, for the partition button. */
    private String modsInTarget() {
        MEInventoryHandler<IAEItemStack> h = ((PartModStorageBus) this.getUpgradeable()).getInternalHandler();
        if (h == null) {
            return "";
        }
        Set<String> mods = new LinkedHashSet<>();
        for (IAEItemStack st : h.getInternal().getAvailableItems(AEApi.instance().storage().getStorageChannel(IItemStorageChannel.class).createList())) {
            ResourceLocation id = st.getItem().getRegistryName();
            if (id != null) {
                mods.add(id.getNamespace());
            }
        }
        return String.join(" ", mods);
    }

    @Override
    protected void loadSettingsFromHost(appeng.api.util.IConfigManager cm) {
        SafeSettings.load(this, cm);
    }
}
