package com.github.glodblock.eae.client.gui;

import appeng.api.implementations.IUpgradeableHost;
import appeng.api.parts.IPart;
import com.github.glodblock.eae.common.parts.PartEntitySpeedTicker;
import com.github.glodblock.eae.common.tile.TileTagInterface;
import com.github.glodblock.eae.container.ContainerEntityTicker;
import com.github.glodblock.eae.common.tile.TileWireless;
import com.github.glodblock.eae.container.ContainerWirelessHub;
import com.github.glodblock.eae.common.parts.PartActiveFormationPlane;
import com.github.glodblock.eae.common.parts.PartSmartAnnihilationPlane;
import com.github.glodblock.eae.container.ContainerPlane;
import appeng.api.parts.IPartHost;
import appeng.api.util.AEPartLocation;
import appeng.parts.AEBasePart;
import appeng.container.AEBaseContainer;
import appeng.container.ContainerOpenContext;
import com.github.glodblock.eae.ExtendedAE;
import com.github.glodblock.eae.common.parts.PartAmountExportBus;
import com.github.glodblock.eae.common.parts.PartFilterExportBus;
import com.github.glodblock.eae.common.parts.PartModStorageBus;
import com.github.glodblock.eae.common.parts.PartPreciseStorageBus;
import com.github.glodblock.eae.common.parts.PartThresholdLevelEmitter;
import com.github.glodblock.eae.container.ContainerAmountBus;
import com.github.glodblock.eae.container.ContainerFilterBus;
import com.github.glodblock.eae.container.ContainerPreciseStorageBus;
import com.github.glodblock.eae.container.ContainerThresholdEmitter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Our part GUIs. Gui id = ordinal << 3 | part side. */
public enum EAEGui {
    MOD_STORAGE_BUS,
    MOD_EXPORT_BUS,
    TAG_EXPORT_BUS,
    PRECISE_STORAGE_BUS,
    PRECISE_EXPORT_BUS,
    THRESHOLD_EXPORT_BUS,
    THRESHOLD_LEVEL_EMITTER,
    ACTIVE_FORMATION_PLANE,
    SMART_ANNIHILATION_PLANE,
    WIRELESS_HUB,
    ENTITY_SPEED_TICKER,
    TAG_INTERFACE;

    public void open(EntityPlayer player, IPart part) {
        TileEntity te = ((AEBasePart) part).getHost().getTile();
        BlockPos p = te.getPos();
        int side = sideOf(part);
        player.openGui(ExtendedAE.INSTANCE, this.ordinal() << 3 | side, te.getWorld(), p.getX(), p.getY(), p.getZ());
    }

    /** Block GUIs (no part): side bits unused. */
    public void openTile(EntityPlayer player, TileEntity te) {
        BlockPos p = te.getPos();
        player.openGui(ExtendedAE.INSTANCE, this.ordinal() << 3 | 7, te.getWorld(), p.getX(), p.getY(), p.getZ());
    }

    private static int sideOf(IPart part) {
        for (AEPartLocation loc : AEPartLocation.values()) {
            if (((AEBasePart) part).getHost().getPart(loc) == part) {
                return loc.ordinal();
            }
        }
        return 6;
    }

    static IPart part(World w, int x, int y, int z, int id) {
        TileEntity te = w.getTileEntity(new BlockPos(x, y, z));
        return te instanceof IPartHost ? ((IPartHost) te).getPart(AEPartLocation.fromOrdinal(id & 7)) : null;
    }

    Object container(InventoryPlayer ip, IPart part) {
        switch (this) {
            case MOD_STORAGE_BUS:
            case MOD_EXPORT_BUS:
            case TAG_EXPORT_BUS:
                return new ContainerFilterBus(ip, part);
            case PRECISE_STORAGE_BUS:
                return new ContainerPreciseStorageBus(ip, (PartPreciseStorageBus) part);
            case PRECISE_EXPORT_BUS:
            case THRESHOLD_EXPORT_BUS:
                return new ContainerAmountBus(ip, (PartAmountExportBus) part);
            case THRESHOLD_LEVEL_EMITTER:
                return new ContainerThresholdEmitter(ip, (PartThresholdLevelEmitter) part);
            case ACTIVE_FORMATION_PLANE:
            case SMART_ANNIHILATION_PLANE:
                return new ContainerPlane(ip, (IUpgradeableHost) part);
            case ENTITY_SPEED_TICKER:
                return new ContainerEntityTicker(ip, (PartEntitySpeedTicker) part);
            default:
                return null;
        }
    }

    boolean accepts(IPart part) {
        switch (this) {
            case MOD_STORAGE_BUS:
                return part instanceof PartModStorageBus;
            case MOD_EXPORT_BUS:
            case TAG_EXPORT_BUS:
                return part instanceof PartFilterExportBus;
            case PRECISE_STORAGE_BUS:
                return part instanceof PartPreciseStorageBus;
            case PRECISE_EXPORT_BUS:
            case THRESHOLD_EXPORT_BUS:
                return part instanceof PartAmountExportBus;
            case THRESHOLD_LEVEL_EMITTER:
                return part instanceof PartThresholdLevelEmitter;
            case ACTIVE_FORMATION_PLANE:
                return part instanceof PartActiveFormationPlane;
            case SMART_ANNIHILATION_PLANE:
                return part instanceof PartSmartAnnihilationPlane;
            case ENTITY_SPEED_TICKER:
                return part instanceof PartEntitySpeedTicker;
            default:
                return false;
        }
    }

    @SideOnly(Side.CLIENT)
    Object gui(Object container) {
        switch (this) {
            case MOD_STORAGE_BUS:
            case MOD_EXPORT_BUS:
                return new GuiModBus((ContainerFilterBus) container, this == MOD_STORAGE_BUS);
            case TAG_EXPORT_BUS:
                return new GuiTagExportBus((ContainerFilterBus) container);
            case PRECISE_STORAGE_BUS:
                return new GuiPreciseStorageBus((ContainerPreciseStorageBus) container);
            case PRECISE_EXPORT_BUS:
            case THRESHOLD_EXPORT_BUS:
                return new GuiAmountBus((ContainerAmountBus) container, this == THRESHOLD_EXPORT_BUS);
            case THRESHOLD_LEVEL_EMITTER:
                return new GuiThresholdEmitter((ContainerThresholdEmitter) container);
            case ACTIVE_FORMATION_PLANE:
                return new GuiPlane((ContainerPlane) container, "item.extendedae:active_formation_plane.name");
            case SMART_ANNIHILATION_PLANE:
                return new GuiPlane((ContainerPlane) container, "item.extendedae:smart_annihilation_plane.name");
            case ENTITY_SPEED_TICKER:
                return new GuiEntityTicker((ContainerEntityTicker) container);
            default:
                return null;
        }
    }

    static Object tileContainer(EAEGui type, EntityPlayer player, TileEntity te) {
        Object c = null;
        if (type == WIRELESS_HUB && te instanceof TileWireless) {
            c = new ContainerWirelessHub(player.inventory, (TileWireless) te);
        } else if (type == TAG_INTERFACE && te instanceof TileTagInterface) {
            c = new ContainerFilterBus(player.inventory, (TileTagInterface) te);
        }
        if (c instanceof AEBaseContainer) {
            ContainerOpenContext ctx = new ContainerOpenContext(te);
            ctx.setWorld(te.getWorld());
            ctx.setX(te.getPos().getX());
            ctx.setY(te.getPos().getY());
            ctx.setZ(te.getPos().getZ());
            ctx.setSide(AEPartLocation.INTERNAL);
            ((AEBaseContainer) c).setOpenContext(ctx);
        }
        return c;
    }

    public static final IGuiHandler HANDLER = new IGuiHandler() {
        @Override
        public Object getServerGuiElement(int id, EntityPlayer player, World w, int x, int y, int z) {
            EAEGui type = values()[id >> 3];
            if (type == WIRELESS_HUB || type == TAG_INTERFACE) {
                return tileContainer(type, player, w.getTileEntity(new BlockPos(x, y, z)));
            }
            IPart part = part(w, x, y, z, id);
            if (part == null || !type.accepts(part)) {
                return null;
            }
            Object c = type.container(player.inventory, part);
            if (c instanceof AEBaseContainer) {
                ContainerOpenContext ctx = new ContainerOpenContext(part);
                ctx.setWorld(w);
                ctx.setX(x);
                ctx.setY(y);
                ctx.setZ(z);
                ctx.setSide(AEPartLocation.fromOrdinal(id & 7));
                ((AEBaseContainer) c).setOpenContext(ctx);
            }
            return c;
        }

        @Override
        public Object getClientGuiElement(int id, EntityPlayer player, World w, int x, int y, int z) {
            EAEGui type = values()[id >> 3];
            if (type == WIRELESS_HUB || type == TAG_INTERFACE) {
                Object c = tileContainer(type, player, w.getTileEntity(new BlockPos(x, y, z)));
                return c instanceof ContainerWirelessHub ? new GuiWirelessHub((ContainerWirelessHub) c)
                        : c instanceof ContainerFilterBus ? new GuiTagExportBus((ContainerFilterBus) c) : null;
            }
            IPart part = part(w, x, y, z, id);
            if (part == null || !type.accepts(part)) {
                return null;
            }
            return type.gui(type.container(player.inventory, part));
        }
    };
}
