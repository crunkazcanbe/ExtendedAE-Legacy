package com.github.glodblock.eae.network;

import com.github.glodblock.eae.EAETags;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class EAENetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(EAETags.MOD_ID);

    private EAENetwork() {
    }

    public static void init() {
        CHANNEL.registerMessage(PacketValue.class, PacketValue.class, 0, Side.SERVER);
    }
}
