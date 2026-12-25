package com.putzwirk.deathless_hearts.network;

import com.putzwirk.deathless_hearts.DeathlessHeartsLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class MoveInputMessage {
    private final boolean moving;

    public MoveInputMessage(boolean moving) {
        this.moving = moving;
    }

    public static void encode(MoveInputMessage message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.moving);
    }

    public static MoveInputMessage decode(FriendlyByteBuf buf) {
        return new MoveInputMessage(buf.readBoolean());
    }

    public static void handle(MoveInputMessage message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                DeathlessHeartsLogic.onMoveInput(sender, message.moving);
            }
        });
        context.setPacketHandled(true);
    }
}
