package com.putzwirk.deathless_hearts.network;

import com.putzwirk.deathless_hearts.Ids;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class Packets {
    private Packets() {
    }

    public record GainAnimation() implements CustomPacketPayload {
        public static final Type<GainAnimation> TYPE = new Type<>(Ids.id("gain"));
        public static final StreamCodec<RegistryFriendlyByteBuf, GainAnimation> STREAM_CODEC =
                StreamCodec.of((buf, payload) -> {
                }, buf -> new GainAnimation());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record TimerSync(float progress, int bonus) implements CustomPacketPayload {
        public static final Type<TimerSync> TYPE = new Type<>(Ids.id("timer_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TimerSync> STREAM_CODEC =
                StreamCodec.of((buf, payload) -> {
                            buf.writeFloat(payload.progress());
                            buf.writeVarInt(payload.bonus());
                        },
                        buf -> new TimerSync(buf.readFloat(), buf.readVarInt()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record MoveInput(boolean moving) implements CustomPacketPayload {
        public static final Type<MoveInput> TYPE = new Type<>(Ids.id("move_input"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MoveInput> STREAM_CODEC =
                StreamCodec.of((buf, payload) -> buf.writeBoolean(payload.moving()),
                        buf -> new MoveInput(buf.readBoolean()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
