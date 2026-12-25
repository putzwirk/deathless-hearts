package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.network.Packets;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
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
        ServerPlayNetworking.send(player, new Packets.GainAnimation());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        ServerPlayNetworking.send(player, new Packets.TimerSync(progress, bonus));
    }

    @Override
    public void sendMoveInput(boolean moving) {
        ClientPlayNetworking.send(new Packets.MoveInput(moving));
    }
}
