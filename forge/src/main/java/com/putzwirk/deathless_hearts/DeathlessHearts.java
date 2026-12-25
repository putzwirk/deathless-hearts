package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.network.GainMessage;
import com.putzwirk.deathless_hearts.network.MoveInputMessage;
import com.putzwirk.deathless_hearts.network.TimerSyncMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

@Mod(Constants.MOD_ID)
public class DeathlessHearts {
    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel channel;

    public DeathlessHearts() {
        channel = NetworkRegistry.newSimpleChannel(new ResourceLocation(Constants.MOD_ID, "main"),
                () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
        int id = 0;
        channel.registerMessage(id++, GainMessage.class, GainMessage::encode, GainMessage::decode,
                GainMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id++, TimerSyncMessage.class, TimerSyncMessage::encode, TimerSyncMessage::decode,
                TimerSyncMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id, MoveInputMessage.class, MoveInputMessage::encode, MoveInputMessage::decode,
                MoveInputMessage::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        DeathlessHeartsCommon.init();
        MinecraftForge.EVENT_BUS.register(this);
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        channel.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        channel.sendToServer(message);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.getServer() != null) {
            DeathlessHeartsLogic.onServerTick(event.getServer());
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlessHeartsLogic.onDeath(player);
        }
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlessHeartsLogic.onRespawn(player);
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlessHeartsLogic.onLogin(player);
        }
    }
}
