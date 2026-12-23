package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.GainAnimationPayload;
import com.putzwirk.deathless_hearts.MoveInputPayload;
import com.putzwirk.deathless_hearts.TimerSyncPayload;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public java.nio.file.Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendGainAnimation(ServerPlayer player) {
        ServerPlayNetworking.send(player, new GainAnimationPayload());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        ServerPlayNetworking.send(player, new TimerSyncPayload(progress, bonus));
    }

    @Override
    public void sendMoveInput(boolean moving) {
        ClientPlayNetworking.send(new MoveInputPayload(moving));
    }
}
