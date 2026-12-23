package com.putzwirk.deathless_hearts;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record GainAnimationPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<GainAnimationPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "gain"));
    public static final StreamCodec<FriendlyByteBuf, GainAnimationPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {}, buf -> new GainAnimationPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
