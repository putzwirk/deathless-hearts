package com.putzwirk.deathless_hearts.network;

import com.putzwirk.deathless_hearts.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class GainMessage {
    public GainMessage() {
    }

    public static void encode(GainMessage message, FriendlyByteBuf buf) {
    }

    public static GainMessage decode(FriendlyByteBuf buf) {
        return new GainMessage();
    }

    public static void handle(GainMessage message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(ClientHooks::showGainAnimation);
        context.setPacketHandled(true);
    }
}
