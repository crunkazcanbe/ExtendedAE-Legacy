package com.github.glodblock.eae.container;

/** Container that accepts text values typed in its GUI (sent by PacketValue). */
public interface IValueReceiver {

    void receiveValue(String key, String value);
}
