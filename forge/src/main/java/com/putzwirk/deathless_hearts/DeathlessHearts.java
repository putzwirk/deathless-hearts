package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.network.GainAnimationMessage;
import com.putzwirk.deathless_hearts.network.MoveInputMessage;
import com.putzwirk.deathless_hearts.network.TimerSyncMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(Constants.MOD_ID)
public class DeathlessHearts {
    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel channel;

    public DeathlessHearts() {
        channel = NetworkRegistry.ChannelBuilder.named(Ids.id("main"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();
        channel.messageBuilder(GainAnimationMessage.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((message, buf) -> {
                })
                .decoder(buf -> new GainAnimationMessage())
                .consumerMainThread((message, context) -> {
                    if (FMLEnvironment.dist.isClient()) {
                        ClientHooks.showGainAnimation();
                    }
                })
                .add();
        channel.messageBuilder(TimerSyncMessage.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((message, buf) -> {
                    buf.writeFloat(message.progress());
                    buf.writeVarInt(message.bonus());
                })
                .decoder(buf -> new TimerSyncMessage(buf.readFloat(), buf.readVarInt()))
                .consumerMainThread((message, context) -> {
                    if (FMLEnvironment.dist.isClient()) {
                        ClientState.setTimerSync(message.progress(), message.bonus());
                    }
                })
                .add();
        channel.messageBuilder(MoveInputMessage.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buf) -> buf.writeBoolean(message.moving()))
                .decoder(buf -> new MoveInputMessage(buf.readBoolean()))
                .consumerMainThread((message, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) {
                        DeathlessHeartsLogic.onMoveInput(player, message.moving());
                    }
                })
                .add();
        DeathlessHeartsCommon.init();
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onServerTick);
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> DeathlessCommands.register(event.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DeathlessHearts::onDeath);
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onRespawn);
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onLogin);
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            DeathlessHeartsLogic.onServerTick(event.getServer());
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlessHeartsLogic.onDeath(player);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlessHeartsLogic.onRespawn(player);
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlessHeartsLogic.onLogin(player);
        }
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        channel.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        channel.sendToServer(message);
    }
}
