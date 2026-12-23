package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class DeathlessHeartsLogic {
    private static final double BASE_HEALTH = 20.0;

    public static void onServerTick(MinecraftServer server) {
        HeartsSavedData data = HeartsSavedData.get(server);
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        boolean touched = false;
        long now = System.currentTimeMillis();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || player.isDeadOrDying()) {
                continue;
            }
            HeartsSavedData.Entry entry = data.get(player.getUUID());
            if (entry.pendingBonusAt != 0) {
                if (now >= entry.pendingBonusAt) {
                    entry.pendingBonusAt = 0;
                    entry.ticks = 0;
                    touched = true;
                    if (entry.bonus < config.maxBonus) {
                        entry.bonus++;
                        applyBonus(player, entry.bonus);
                        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 1.0F));
                        ServerLevel level = player.serverLevel();
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.2F);
                        Services.PLATFORM.sendGainAnimation(player);
                        syncPlayer(player, entry, config);
                    }
                }
            } else if (!isAfk(entry, config, now) && entry.bonus < config.maxBonus) {
                entry.ticks++;
                touched = true;
                if (entry.ticks >= config.ticksForBonus(entry.bonus)) {
                    entry.pendingBonusAt = now + 1000L;
                }
            }
            if (player.tickCount % 20 == 0) {
                syncPlayer(player, entry, config);
            }
        }
        if (touched) {
            data.setDirty();
        }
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
        if (entry.bonus >= config.maxBonus || entry.pendingBonusAt != 0) {
            return false;
        }
        entry.pendingBonusAt = System.currentTimeMillis() + 1000L;
        data.setDirty();
        return true;
    }

    public static void clearBonus(ServerPlayer player) {
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.bonus = 0;
        entry.ticks = 0;
        entry.pendingBonusAt = 0;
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
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.lastWasdMs = System.currentTimeMillis();
        applyBonus(player, entry.bonus);
        syncPlayer(player, entry, DeathlessHeartsConfig.get());
    }

    public static void onLogin(ServerPlayer player) {
        HeartsSavedData data = HeartsSavedData.get(player.server);
        HeartsSavedData.Entry entry = data.get(player.getUUID());
        entry.lastWasdMs = System.currentTimeMillis();
        applyBonus(player, entry.bonus);
        syncPlayer(player, entry, DeathlessHeartsConfig.get());
    }

    private static void applyBonus(ServerPlayer player, int bonus) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr != null) {
            attr.setBaseValue(BASE_HEALTH + bonus);
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static boolean isAfk(HeartsSavedData.Entry entry, DeathlessHeartsConfig config, long now) {
        if (config.afkSeconds <= 0) {
            return false;
        }
        return now - entry.lastWasdMs > (long) config.afkSeconds * 1000L;
    }

    private static void syncPlayer(ServerPlayer player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr != null && attr.getBaseValue() != BASE_HEALTH + entry.bonus) {
            applyBonus(player, entry.bonus);
        }
        float progress = 0.0F;
        if (entry.bonus < config.maxBonus) {
            long needed = config.ticksForBonus(entry.bonus);
            if (needed > 0) {
                progress = Math.max(0.0F, Math.min(1.0F, (float) entry.ticks / (float) needed));
            }
        }
        Services.PLATFORM.sendTimerSync(player, progress, entry.bonus);
    }
}
