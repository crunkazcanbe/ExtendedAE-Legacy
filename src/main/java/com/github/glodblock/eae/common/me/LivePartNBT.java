package com.github.glodblock.eae.common.me;

import appeng.api.parts.IPart;
import appeng.me.helpers.AENetworkProxy;
import appeng.parts.AEBasePart;
import net.minecraft.nbt.NBTTagCompound;

import java.lang.reflect.Field;

/**
 * Loads saved NBT into a part that is already on a grid (IO bus upgrade, unpacking a packaged
 * part). AE2's proxy refuses to reload grid-node data once the node is in a grid and throws
 * before the part reads its own config, so the node is hidden from the proxy for the call.
 */
public final class LivePartNBT {

    private static final Field NODE;
    private static final Field DATA;

    static {
        try {
            NODE = AENetworkProxy.class.getDeclaredField("node");
            DATA = AENetworkProxy.class.getDeclaredField("data");
            NODE.setAccessible(true);
            DATA.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    private LivePartNBT() {
    }

    public static void load(IPart part, NBTTagCompound data) {
        if (!(part instanceof AEBasePart)) {
            part.readFromNBT(data);
            return;
        }
        AENetworkProxy proxy = ((AEBasePart) part).getProxy();
        try {
            Object node = NODE.get(proxy);
            NODE.set(proxy, null);
            try {
                part.readFromNBT(data);
            } finally {
                NODE.set(proxy, node);
                DATA.set(proxy, null);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
