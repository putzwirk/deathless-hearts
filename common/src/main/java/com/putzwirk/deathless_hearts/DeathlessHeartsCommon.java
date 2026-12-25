package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;

public final class DeathlessHeartsCommon {
    private DeathlessHeartsCommon() {
    }

    public static void init() {
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        Constants.LOG.info("Deathless Hearts loaded on {} ({}) with baseMinutes={}, minutesPerBonus={}, maxBonus={}, afkSeconds={}",
                Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName(),
                config.baseMinutes, config.minutesPerBonus, config.maxBonus, config.afkSeconds);
    }
}
