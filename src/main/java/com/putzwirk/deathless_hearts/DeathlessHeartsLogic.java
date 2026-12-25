package com.putzwirk.deathless_hearts;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.WorldServer;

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
        long now = server.getWorld(0).getTotalWorldTime();
        boolean touched = false;
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || player.isDead) {
                continue;
            }
            HeartsSavedData.Entry entry = data.get(player.getUniqueID());
            if (clampBonus(player, entry, config)) {
                touched = true;
            }
            touched |= tickPlayer(player, entry, config, now);
            if (player.ticksExisted % SYNC_INTERVAL_TICKS == 0) {
                syncPlayer(player, entry, config);
            }
        }
        if (touched) {
            data.markDirty();
        }
    }

    private static boolean tickPlayer(EntityPlayerMP player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config, long now) {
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

    private static void grantPendingBonus(EntityPlayerMP player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        entry.bonus++;
        BonusHealth.apply(player, entry.bonus);
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 1.0F));
        WorldServer world = player.mcServer.getWorld(player.dimension);
        world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6F, 1.2F);
        DeathlessHeartsNetwork.sendGainAnimation(player);
        syncPlayer(player, entry, config);
    }

    public static void onMoveInput(EntityPlayerMP player, boolean moving) {
        if (!moving || player.isDead || player.isSpectator()) {
            return;
        }
        HeartsSavedData data = HeartsSavedData.get(player.mcServer);
        HeartsSavedData.Entry entry = data.get(player.getUniqueID());
        entry.lastWasdTick = player.mcServer.getWorld(0).getTotalWorldTime();
        data.markDirty();
    }

    public static GrantResult grantBonus(EntityPlayerMP player) {
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        HeartsSavedData data = HeartsSavedData.get(player.mcServer);
        HeartsSavedData.Entry entry = data.get(player.getUniqueID());
        if (entry.bonus >= config.maxBonus) {
            return GrantResult.AT_MAX;
        }
        if (entry.pendingBonusTick != 0L) {
            return GrantResult.ALREADY_PENDING;
        }
        entry.pendingBonusTick = player.mcServer.getWorld(0).getTotalWorldTime() + BONUS_GRANT_DELAY_TICKS;
        data.markDirty();
        return GrantResult.GRANTED;
    }

    public static void clearBonus(EntityPlayerMP player) {
        HeartsSavedData data = HeartsSavedData.get(player.mcServer);
        HeartsSavedData.Entry entry = data.get(player.getUniqueID());
        entry.bonus = 0;
        entry.ticks = 0L;
        entry.pendingBonusTick = 0L;
        BonusHealth.apply(player, 0);
        DeathlessHeartsNetwork.sendTimerSync(player, 0.0F, 0);
        data.markDirty();
    }

    public static void onDeath(EntityPlayerMP player) {
        HeartsSavedData.get(player.mcServer).clear(player.getUniqueID());
        BonusHealth.apply(player, 0);
        DeathlessHeartsNetwork.sendTimerSync(player, 0.0F, 0);
    }

    public static void onRespawn(EntityPlayerMP player) {
        initPlayer(player);
    }

    public static void onLogin(EntityPlayerMP player) {
        initPlayer(player);
    }

    private static void initPlayer(EntityPlayerMP player) {
        HeartsSavedData data = HeartsSavedData.get(player.mcServer);
        HeartsSavedData.Entry entry = data.get(player.getUniqueID());
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        if (entry.lastWasdTick == 0L) {
            entry.lastWasdTick = player.mcServer.getWorld(0).getTotalWorldTime();
            data.markDirty();
        }
        BonusHealth.migrateLegacyBase(player, entry.bonus);
        if (clampBonus(player, entry, config)) {
            data.markDirty();
        }
        BonusHealth.apply(player, entry.bonus);
        syncPlayer(player, entry, config);
    }

    private static boolean clampBonus(EntityPlayerMP player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
        int capped = Math.max(0, Math.min(entry.bonus, config.maxBonus));
        if (capped == entry.bonus) {
            return false;
        }
        entry.bonus = capped;
        entry.ticks = 0L;
        entry.pendingBonusTick = 0L;
        BonusHealth.apply(player, capped);
        DeathlessHeartsNetwork.sendTimerSync(player, 0.0F, capped);
        return true;
    }

    private static boolean isAfk(HeartsSavedData.Entry entry, DeathlessHeartsConfig config, long now) {
        if (config.afkSeconds <= 0) {
            return false;
        }
        long limit = (long) config.afkSeconds * TICKS_PER_SECOND + AFK_GRACE_TICKS;
        return now - entry.lastWasdTick > limit;
    }

    private static void syncPlayer(EntityPlayerMP player, HeartsSavedData.Entry entry, DeathlessHeartsConfig config) {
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
        DeathlessHeartsNetwork.sendTimerSync(player, progress, entry.bonus);
    }
}
