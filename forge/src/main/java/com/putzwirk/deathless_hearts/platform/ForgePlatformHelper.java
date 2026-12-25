package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.DeathlessHearts;
import com.putzwirk.deathless_hearts.network.GainAnimationMessage;
import com.putzwirk.deathless_hearts.network.MoveInputMessage;
import com.putzwirk.deathless_hearts.network.TimerSyncMessage;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

public class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendGainAnimation(ServerPlayer player) {
        DeathlessHearts.sendToPlayer(player, new GainAnimationMessage());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        DeathlessHearts.sendToPlayer(player, new TimerSyncMessage(progress, bonus));
    }

    @Override
    public void sendMoveInput(boolean moving) {
        DeathlessHearts.sendToServer(new MoveInputMessage(moving));
    }
}
