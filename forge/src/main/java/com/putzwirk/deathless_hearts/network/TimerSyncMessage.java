package com.putzwirk.deathless_hearts.network;

import com.putzwirk.deathless_hearts.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TimerSyncMessage {
    private final float progress;
    private final int bonus;

    public TimerSyncMessage(float progress, int bonus) {
        this.progress = progress;
        this.bonus = bonus;
    }

    public static void encode(TimerSyncMessage message, FriendlyByteBuf buf) {
        buf.writeFloat(message.progress);
        buf.writeVarInt(message.bonus);
    }

    public static TimerSyncMessage decode(FriendlyByteBuf buf) {
        return new TimerSyncMessage(buf.readFloat(), buf.readVarInt());
    }

    public static void handle(TimerSyncMessage message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> ClientState.setTimerSync(message.progress, message.bonus));
        context.setPacketHandled(true);
    }
}
