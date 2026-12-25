package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class DeathlessHeartsLogic {
    private static final double BASE_HEALTH = 20.0;
    private static final long BONUS_GRANT_DELAY_MS = 1000L;
    private static final int SYNC_INTERVAL_TICKS = 20;

    private DeathlessHeartsLogic() {
    }

    public static void onServerTick(MinecraftServer server) {
        HeartsSavedData data = HeartsSavedData.get(server);
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        long now = System.currentTimeMillis();
        boolean touched = false;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || player.isDeadOrDying()) {
                continue;
            }
            HeartsSavedData.Entry entry = data.get(player.getUUID());
            touched |= tickPlayer(player, entry, config, now);
            if (player.tickCount % SYNC_INTERVAL_TICKS == 0) {
                syncPlayer(player, entry, config);
            }
        }
        if (touched) {
            data.setDirty();
        }
    }

    private static boolean tickPlayer(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config, long now) {
        if (entry.pendingBonusAt != 0L) {
            if (now < entry.pendingBonusAt) {
                return false;
            }
            entry.pendingBonusAt = 0L;
            entry.ticks = 0L;
            if (entry.bonus < config.maxBonus) {
                grantPendingBonus(player, entry, config);
            }
            return true;
        }
        if (!isAfk(entry, config, now) && entry.bonus < config.maxBonus) {
            entry.ticks++;
            if (entry.ticks >= config.ticksForBonus(entry.bonus)) {
                entry.pendingBonusAt = now + BONUS_GRANT_DELAY_MS;
            }
            return true;
        }
        return false;
    }

    private static void grantPendingBonus(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        entry.bonus++;
        applyBonus(player, entry.bonus);
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 1.0F));
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.2F);
        Services.PLATFORM.sendGainAnimation(player);
        syncPlayer(player, entry, config);
    }

    public static void onMoveInput(ServerPlayer player, boolean moving) {
        if (!moving) {
            return;
        }
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.lastWasdMs = System.currentTimeMillis();
        data.setDirty();
    }

    public static boolean grantBonus(ServerPlayer player) {
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        if (entry.bonus >= config.maxBonus || entry.pendingBonusAt != 0L) {
            return false;
        }
        entry.pendingBonusAt = System.currentTimeMillis() + BONUS_GRANT_DELAY_MS;
        data.setDirty();
        return true;
    }

    public static void clearBonus(ServerPlayer player) {
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.bonus = 0;
        entry.ticks = 0L;
        entry.pendingBonusAt = 0L;
        applyBonus(player, 0);
        Services.PLATFORM.sendTimerSync(player, 0.0F, 0);
        data.setDirty();
    }

    public static void onDeath(ServerPlayer player) {
        HeartsSavedData.get(player.server).clear(player.getUUID());
        applyBonus(player, 0);
        Services.PLATFORM.sendTimerSync(player, 0.0F, 0);
    }

    public static void onRespawn(ServerPlayer player) {
        initPlayer(player);
    }

    public static void onLogin(ServerPlayer player) {
        initPlayer(player);
    }

    private static void initPlayer(ServerPlayer player) {
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.lastWasdMs = System.currentTimeMillis();
        applyBonus(player, entry.bonus);
        syncPlayer(player, entry, DeathlessHeartsConfig.get());
    }

    private static void applyBonus(ServerPlayer player, int bonus) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(BASE_HEALTH + bonus);
        }
        float maxHealth = player.getMaxHealth();
        if (player.getHealth() > maxHealth) {
            player.setHealth(maxHealth);
        }
    }

    private static boolean isAfk(HeartsSavedData.Entry entry, DeathlessHeartsConfig config, long now) {
        if (config.afkSeconds <= 0) {
            return false;
        }
        return now - entry.lastWasdMs > (long) config.afkSeconds * 1000L;
    }

    private static void syncPlayer(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null && attribute.getBaseValue() != BASE_HEALTH + entry.bonus) {
            applyBonus(player, entry.bonus);
        }
        float progress = 0.0F;
        if (entry.bonus < config.maxBonus) {
            long neededTicks = config.ticksForBonus(entry.bonus);
            if (neededTicks > 0L) {
                progress = Math.max(0.0F, Math.min(1.0F, (float) entry.ticks / (float) neededTicks));
            }
        }
        Services.PLATFORM.sendTimerSync(player, progress, entry.bonus);
    }
}
