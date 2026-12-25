package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.network.Packets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class DeathlessHeartsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Packets.GainAnimation.TYPE,
                (payload, context) -> context.client().execute(GainOverlay::show));
        ClientPlayNetworking.registerGlobalReceiver(Packets.TimerSync.TYPE,
                (payload, context) -> context.client().execute(() -> ClientState.setTimerSync(payload.progress(), payload.bonus())));
    }
}
