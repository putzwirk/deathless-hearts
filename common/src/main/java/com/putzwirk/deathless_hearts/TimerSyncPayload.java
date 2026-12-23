package com.putzwirk.deathless_hearts;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TimerSyncPayload(float progress, int bonus) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TimerSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "timer_sync"));
    public static final StreamCodec<FriendlyByteBuf, TimerSyncPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                        buf.writeFloat(payload.progress());
                        buf.writeVarInt(payload.bonus());
                    },
                    buf -> new TimerSyncPayload(buf.readFloat(), buf.readVarInt()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
