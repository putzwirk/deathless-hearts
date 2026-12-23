package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.GainAnimationPayload;
import com.putzwirk.deathless_hearts.MoveInputPayload;
import com.putzwirk.deathless_hearts.TimerSyncPayload;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Forge";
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
        return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendGainAnimation(ServerPlayer player) {
        com.putzwirk.deathless_hearts.DeathlessHearts.sendToPlayer(player, new GainAnimationPayload());
    }

    @Override
    public void sendTimerSync(ServerPlayer player, float progress, int bonus) {
        com.putzwirk.deathless_hearts.DeathlessHearts.sendToPlayer(player, new TimerSyncPayload(progress, bonus));
    }

    @Override
    public void sendMoveInput(boolean moving) {
        com.putzwirk.deathless_hearts.DeathlessHearts.sendToServer(new MoveInputPayload(moving));
    }
}
