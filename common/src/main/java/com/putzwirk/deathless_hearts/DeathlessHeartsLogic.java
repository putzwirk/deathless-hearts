package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class DeathlessHeartsLogic {
    private static final long BONUS_GRANT_DELAY_TICKS = 20L;
    private static final int SYNC_INTERVAL_TICKS = 20;
    private static final long AFK_GRACE_TICKS = 5L;
    private static final long TICKS_PER_SECOND = 20L;

    public enum GrantResult {
        GRANTED,
        ALREADY_PENDING,
        AT_MAX
    }

    private DeathlessHeartsLogic() {
    }

    public static void onServerTick(MinecraftServer server) {
        HeartsSavedData data = HeartsSavedData.get(server);
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        long now = server.overworld().getGameTime();
        boolean touched = false;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || player.isDeadOrDying()) {
                continue;
            }
            HeartsSavedData.Entry entry = data.get(player.getUUID());
            if (clampBonus(player, entry, config)) {
                touched = true;
            }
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
        if (entry.pendingBonusTick != 0L) {
            if (now < entry.pendingBonusTick) {
                return false;
            }
            entry.pendingBonusTick = 0L;
            entry.ticks = 0L;
            if (entry.bonus < config.maxBonus) {
                grantPendingBonus(player, entry, config);
            }
            return true;
        }
        if (!isAfk(entry, config, now) && entry.bonus < config.maxBonus) {
            entry.ticks++;
            if (entry.ticks >= config.ticksForBonus(entry.bonus)) {
                entry.pendingBonusTick = now + BONUS_GRANT_DELAY_TICKS;
            }
            return true;
        }
        return false;
    }

    private static void grantPendingBonus(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        entry.bonus++;
        applyBonus(player, entry.bonus);
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 1.0F));
        ServerLevel level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.2F);
        Services.PLATFORM.sendGainAnimation(player);
        syncPlayer(player, entry, config);
    }

    public static void onMoveInput(ServerPlayer player, boolean moving) {
        if (!moving || player.isDeadOrDying() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        HeartsSavedData data = HeartsSavedData.get(server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.lastWasdTick = server.overworld().getGameTime();
        data.setDirty();
    }

    public static GrantResult grantBonus(ServerPlayer player) {
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        MinecraftServer server = player.level().getServer();
        HeartsSavedData data = HeartsSavedData.get(server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        if (entry.bonus >= config.maxBonus) {
            return GrantResult.AT_MAX;
        }
        if (entry.pendingBonusTick != 0L) {
            return GrantResult.ALREADY_PENDING;
        }
        entry.pendingBonusTick = server.overworld().getGameTime() + BONUS_GRANT_DELAY_TICKS;
        data.setDirty();
        return GrantResult.GRANTED;
    }

    public static void clearBonus(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        HeartsSavedData data = HeartsSavedData.get(server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.bonus = 0;
        entry.ticks = 0L;
        entry.pendingBonusTick = 0L;
        applyBonus(player, 0);
        Services.PLATFORM.sendTimerSync(player, 0.0F, 0);
        data.setDirty();
    }

    public static void onDeath(ServerPlayer player) {
        HeartsSavedData.get(player.level().getServer()).clear(player.getUUID());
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
        MinecraftServer server = player.level().getServer();
        HeartsSavedData data = HeartsSavedData.get(server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        if (entry.lastWasdTick == 0L) {
            entry.lastWasdTick = server.overworld().getGameTime();
            data.setDirty();
        }
        BonusHealth.migrateLegacyBase(player, entry.bonus);
        if (clampBonus(player, entry, config)) {
            data.setDirty();
        }
        BonusHealth.apply(player, entry.bonus);
        syncPlayer(player, entry, config);
    }

    private static boolean clampBonus(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        int capped = Math.max(0, Math.min(entry.bonus, config.maxBonus));
        if (capped == entry.bonus) {
            return false;
        }
        entry.bonus = capped;
        entry.ticks = 0L;
        entry.pendingBonusTick = 0L;
        BonusHealth.apply(player, capped);
        Services.PLATFORM.sendTimerSync(player, 0.0F, capped);
        return true;
    }

    private static void applyBonus(ServerPlayer player, int bonus) {
        BonusHealth.apply(player, bonus);
    }

    private static boolean isAfk(HeartsSavedData.Entry entry, DeathlessHeartsConfig config, long now) {
        if (config.afkSeconds <= 0) {
            return false;
        }
        long limit = (long) config.afkSeconds * TICKS_PER_SECOND + AFK_GRACE_TICKS;
        return now - entry.lastWasdTick > limit;
    }

    private static void syncPlayer(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        if (!BonusHealth.matches(player, entry.bonus)) {
            BonusHealth.apply(player, entry.bonus);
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
