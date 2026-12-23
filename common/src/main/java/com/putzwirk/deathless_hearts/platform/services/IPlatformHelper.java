package com.putzwirk.deathless_hearts.platform.services;

import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public interface IPlatformHelper {

    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();

    void sendGainAnimation(ServerPlayer player);

    void sendTimerSync(ServerPlayer player, float progress, int bonus);

    void sendMoveInput(boolean moving);

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
