package com.putzwirk.deathless_hearts;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;

@Mod(Constants.MOD_ID)
public class DeathlessHearts {
    private static Channel<CustomPacketPayload> channel;

    public DeathlessHearts() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "main"))
                .networkProtocolVersion(1)
                .acceptedVersions(Channel.VersionTest.exact(1))
                .payloadChannel()
                .play()
                .bidirectional()
                .add(GainAnimationPayload.TYPE, codec(GainAnimationPayload.STREAM_CODEC), (payload, context) -> {
                    context.setPacketHandled(true);
                    context.enqueueWork(ClientHooks::showGainAnimation);
                })
                .add(TimerSyncPayload.TYPE, codec(TimerSyncPayload.STREAM_CODEC), (payload, context) -> {
                    context.setPacketHandled(true);
                    context.enqueueWork(() -> ClientState.setTimerSync(payload.progress(), payload.bonus()));
                })
                .add(MoveInputPayload.TYPE, codec(MoveInputPayload.STREAM_CODEC), (payload, context) -> {
                    context.setPacketHandled(true);
                    context.enqueueWork(() -> {
                        ServerPlayer player = context.getSender();
                        if (player != null) {
                            DeathlessHeartsLogic.onMoveInput(player, payload.moving());
                        }
                    });
                })
                .build();
        DeathlessHeartsCommon.init();
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onServerTick);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.RegisterCommandsEvent event) -> DeathlessCommands.register(event.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onDeath);
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onRespawn);
        MinecraftForge.EVENT_BUS.addListener(DeathlessHearts::onLogin);
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> StreamCodec<RegistryFriendlyByteBuf, T> codec(StreamCodec<?, T> codec) {
        return (StreamCodec<RegistryFriendlyByteBuf, T>) codec;
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        channel.send(payload, PacketDistributor.PLAYER.with(player));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        channel.send(payload, PacketDistributor.SERVER.noArg());
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            net.minecraft.server.MinecraftServer server =
                    net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                DeathlessHeartsLogic.onServerTick(server);
            }
        }
    }

    private static void onDeath(LivingDeathEvent event) {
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
}
