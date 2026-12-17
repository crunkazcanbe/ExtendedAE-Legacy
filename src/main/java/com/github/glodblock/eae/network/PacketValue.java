package com.github.glodblock.eae.network;

import com.github.glodblock.eae.container.IValueReceiver;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: a GUI field changed ("filter0" = "minecraft", "upper" = "100", ...). */
public class PacketValue implements IMessage, IMessageHandler<PacketValue, IMessage> {

    private String key = "";
    private String value = "";

    public PacketValue() {
    }

    public PacketValue(String key, String value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.key = ByteBufUtils.readUTF8String(buf);
        this.value = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.key);
        ByteBufUtils.writeUTF8String(buf, this.value);
    }

    @Override
    public IMessage onMessage(PacketValue msg, MessageContext ctx) {
        EntityPlayerMP player = ctx.getServerHandler().player;
        player.getServerWorld().addScheduledTask(() -> {
            if (player.openContainer instanceof IValueReceiver) {
                ((IValueReceiver) player.openContainer).receiveValue(msg.key, msg.value);
            }
        });
        return null;
    }
}
