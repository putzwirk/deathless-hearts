package com.putzwirk.deathless_hearts;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class DeathlessHeartsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(GainAnimationPayload.TYPE,
                (payload, context) -> context.client().execute(GainOverlay::show));
        ClientPlayNetworking.registerGlobalReceiver(TimerSyncPayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientState.setTimerSync(payload.progress(), payload.bonus())));
    }
}
