package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.network.Packets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class DeathlessHeartsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Packets.GAIN,
                (client, handler, buf, responseSender) -> client.execute(GainOverlay::show));
        ClientPlayNetworking.registerGlobalReceiver(Packets.TIMER_SYNC,
                (client, handler, buf, responseSender) -> {
                    float progress = buf.readFloat();
                    int bonus = buf.readVarInt();
                    client.execute(() -> ClientState.setTimerSync(progress, bonus));
                });
    }
}
