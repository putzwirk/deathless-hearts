package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.network.Packets;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendGainAnimation(ServerPlayer player) {
        sendToPlayer(player, Packets.GAIN, PacketByteBufs.create());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeFloat(progress);
        buf.writeVarInt(bonus);
        sendToPlayer(player, Packets.TIMER_SYNC, buf);
    }

    @Override
    public void sendMoveInput(boolean moving) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(moving);
        ClientPlayNetworking.send(Packets.MOVE_INPUT, buf);
    }

    private static void sendToPlayer(ServerPlayer player, ResourceLocation channel, FriendlyByteBuf buf) {
        ServerPlayNetworking.send(player, channel, buf);
    }
}
