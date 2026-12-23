package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.GainAnimationPayload;
import com.putzwirk.deathless_hearts.MoveInputPayload;
import com.putzwirk.deathless_hearts.TimerSyncPayload;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public java.nio.file.Path getConfigDir() {
        return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendGainAnimation(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new GainAnimationPayload());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        PacketDistributor.sendToPlayer(player, new TimerSyncPayload(progress, bonus));
    }

    @Override
    public void sendMoveInput(boolean moving) {
        PacketDistributor.sendToServer(new MoveInputPayload(moving));
    }
}
