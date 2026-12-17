package com.github.glodblock.eae.common.tile;

import appeng.api.AEApi;
import appeng.api.exceptions.FailedConnectionException;
import appeng.api.implementations.tiles.IColorableTile;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import appeng.api.util.AEPartLocation;
import appeng.me.GridNode;
import appeng.tile.grid.AENetworkTile;
import com.github.glodblock.eae.common.EAEConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * ME Wireless Connector (1 link) / Hub (8 links): links set with the Wireless Setup Kit become
 * real grid connections (like a quantum bridge, same dimension, limited range). Power grows
 * with distance: max(1, d*ln d). Colour works like a cable colour.
 */
public class TileWireless extends AENetworkTile implements ITickable, IColorableTile {

    private final List<BlockPos> links = new ArrayList<>();
    private AEColor color = AEColor.TRANSPARENT;
    private boolean connected;
    private int ticks;
    private boolean dirty = true;

    public TileWireless() {
        this.getProxy().setFlags(GridFlags.DENSE_CAPACITY);
        this.getProxy().setIdlePowerUsage(1.0);
    }

    public int maxLinks() {
        return 1;
    }

    public List<BlockPos> getLinks() {
        return this.links;
    }

    public boolean isConnected() {
        return this.connected;
    }

    public int usedChannels() {
        IGridNode n = this.getProxy().getNode();
        return n instanceof GridNode ? ((GridNode) n).usedChannels() : 0;
    }

    public double getPowerUse() {
        return this.getProxy().getIdlePowerUsage();
    }

    @Override
    public AECableType getCableConnectionType(AEPartLocation dir) {
        return AECableType.DENSE_SMART;
    }

    /** Both ends store each other; false if either is full / same block / other dimension. */
    public static boolean link(TileWireless a, TileWireless b) {
        if (a == b || a.links.contains(b.pos) || a.links.size() >= a.maxLinks() || b.links.size() >= b.maxLinks()
                || a.world != b.world) {
            return false;
        }
        a.links.add(b.pos.toImmutable());
        b.links.add(a.pos.toImmutable());
        a.changed();
        b.changed();
        return true;
    }

    public void unlink(BlockPos other) {
        this.links.remove(other);
        TileWireless o = this.loaded(other);
        if (o != null) {
            o.links.remove(this.pos);
            IGridConnection c = find(this.getProxy().getNode(), o.getProxy().getNode());
            if (c != null) {
                c.destroy();
            }
            o.changed();
        }
        this.changed();
    }

    /** Called when the block is broken (not on chunk unload): frees the partner's port. */
    public void unlinkAll() {
        for (BlockPos p : new ArrayList<>(this.links)) {
            this.unlink(p);
        }
    }

    private void changed() {
        this.dirty = true;
        this.markDirty();
        this.markForUpdate();
    }

    private TileWireless loaded(BlockPos p) {
        if (this.world == null || !this.world.isBlockLoaded(p)) {
            return null;
        }
        TileEntity te = this.world.getTileEntity(p);
        return te instanceof TileWireless ? (TileWireless) te : null;
    }

    private static IGridConnection find(IGridNode a, IGridNode b) {
        if (a == null || b == null) {
            return null;
        }
        for (IGridConnection c : a.getConnections()) {
            if (c.getOtherSide(a) == b) {
                return c;
            }
        }
        return null;
    }

    @Override
    public void update() {
        if (this.world.isRemote || (++this.ticks % 20 != 0 && !this.dirty)) {
            return;
        }
        this.dirty = false;
        IGridNode me = this.getProxy().getNode();
        if (me == null) {
            return;
        }
        double power = 0;
        boolean any = false;
        for (BlockPos p : this.links) {
            TileWireless o = this.loaded(p);
            IGridNode on = o == null ? null : o.getProxy().getNode();
            double d = Math.sqrt(this.pos.distanceSq(p));
            boolean ok = on != null && o.links.contains(this.pos) && d <= EAEConfig.wirelessRange;
            IGridConnection c = find(me, on);
            if (ok) {
                any = true;
                double dd = Math.max(d, Math.E);
                power += Math.max(1.0, dd * Math.log(dd));
                if (c == null) {
                    try {
                        AEApi.instance().grid().createGridConnection(me, on);
                    } catch (FailedConnectionException e) {
                        any = false;
                    }
                }
            } else if (c != null) {
                c.destroy();
            }
        }
        this.getProxy().setIdlePowerUsage(Math.max(1.0, power) * EAEConfig.wirelessPowerMultiplier);
        if (any != this.connected) {
            this.connected = any;
            this.markForUpdate();
        }
    }

    @Override
    public AEColor getColor() {
        return this.color;
    }

    @Override
    public boolean recolourBlock(EnumFacing side, AEColor c, EntityPlayer who) {
        if (c == this.color) {
            return false;
        }
        this.color = c;
        this.getProxy().setColor(c);
        if (this.getProxy().getNode() != null) {
            this.getProxy().getNode().updateState();
        }
        this.changed();
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.links.clear();
        NBTTagList l = data.getTagList("links", 4);
        for (int i = 0; i < l.tagCount(); i++) {
            this.links.add(BlockPos.fromLong(((NBTTagLong) l.get(i)).getLong()));
        }
        this.color = data.hasKey("color") ? AEColor.valueOf(data.getString("color")) : AEColor.TRANSPARENT;
        this.getProxy().setColor(this.color);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        NBTTagList l = new NBTTagList();
        for (BlockPos p : this.links) {
            l.appendTag(new NBTTagLong(p.toLong()));
        }
        data.setTag("links", l);
        data.setString("color", this.color.name());
        return data;
    }

    @Override
    protected boolean readFromStream(ByteBuf data) throws IOException {
        boolean c = super.readFromStream(data);
        AEColor oc = this.color;
        boolean on = this.connected;
        this.color = AEColor.values()[data.readByte()];
        this.connected = data.readBoolean();
        this.links.clear();
        int n = data.readByte();
        for (int i = 0; i < n; i++) {
            this.links.add(BlockPos.fromLong(data.readLong()));
        }
        return c || oc != this.color || on != this.connected;
    }

    @Override
    protected void writeToStream(ByteBuf data) throws IOException {
        super.writeToStream(data);
        data.writeByte(this.color.ordinal());
        data.writeBoolean(this.connected);
        data.writeByte(this.links.size());
        for (BlockPos p : this.links) {
            data.writeLong(p.toLong());
        }
    }
}
