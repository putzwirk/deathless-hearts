package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.network.Packets;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Constants.MOD_ID)
public class DeathlessHearts {
    public DeathlessHearts(IEventBus eventBus) {
        eventBus.addListener(this::registerPayloads);
        DeathlessHeartsCommon.init();
        NeoForge.EVENT_BUS.addListener(DeathlessHearts::onServerTick);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> DeathlessCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, DeathlessHearts::onDeath);
        NeoForge.EVENT_BUS.addListener(DeathlessHearts::onRespawn);
        NeoForge.EVENT_BUS.addListener(DeathlessHearts::onLogin);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(Packets.GainAnimation.TYPE, Packets.GainAnimation.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(ClientHooks::showGainAnimation))
                .playToClient(Packets.TimerSync.TYPE, Packets.TimerSync.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> ClientState.setTimerSync(payload.progress(), payload.bonus())))
                .playToServer(Packets.MoveInput.TYPE, Packets.MoveInput.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> {
                            if (context.player() instanceof ServerPlayer player) {
                                DeathlessHeartsLogic.onMoveInput(player, payload.moving());
                            }
                        }));
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        DeathlessHeartsLogic.onServerTick(event.getServer());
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
}
