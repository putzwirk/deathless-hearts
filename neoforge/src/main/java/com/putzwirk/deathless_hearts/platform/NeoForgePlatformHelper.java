package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.network.Packets;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;

public class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendGainAnimation(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new Packets.GainAnimation());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        PacketDistributor.sendToPlayer(player, new Packets.TimerSync(progress, bonus));
    }

    @Override
    public void sendMoveInput(boolean moving) {
        ClientPacketDistributor.sendToServer(new Packets.MoveInput(moving));
    }
}
