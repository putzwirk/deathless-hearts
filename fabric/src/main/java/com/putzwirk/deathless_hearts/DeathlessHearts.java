package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.network.Packets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class DeathlessHearts implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(Packets.GainAnimation.TYPE, Packets.GainAnimation.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(Packets.TimerSync.TYPE, Packets.TimerSync.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(Packets.MoveInput.TYPE, Packets.MoveInput.STREAM_CODEC);
        DeathlessHeartsCommon.init();
        ServerTickEvents.END_SERVER_TICK.register(DeathlessHeartsLogic::onServerTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> DeathlessCommands.register(dispatcher));
        ServerPlayNetworking.registerGlobalReceiver(Packets.MoveInput.TYPE,
                (payload, context) -> context.player().server.execute(
                        () -> DeathlessHeartsLogic.onMoveInput(context.player(), payload.moving())));
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player) {
                DeathlessHeartsLogic.onDeath(player);
            }
            return true;
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> DeathlessHeartsLogic.onRespawn(newPlayer));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> DeathlessHeartsLogic.onLogin(handler.getPlayer()));
    }
}
