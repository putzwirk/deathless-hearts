package com.putzwirk.deathless_hearts;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class DeathlessHeartsNetwork {
    private static SimpleNetworkWrapper channel;

    private DeathlessHeartsNetwork() {
    }

    public static void init() {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(Constants.MOD_ID);
        channel.registerMessage(GainMessageHandler.class, GainMessage.class, 0, Side.CLIENT);
        channel.registerMessage(TimerSyncMessageHandler.class, TimerSyncMessage.class, 1, Side.CLIENT);
        channel.registerMessage(MoveInputMessageHandler.class, MoveInputMessage.class, 2, Side.SERVER);
    }

    public static void sendGainAnimation(EntityPlayerMP player) {
        channel.sendTo(new GainMessage(), player);
    }

    public static void sendTimerSync(EntityPlayerMP player, float progress, int bonus) {
        channel.sendTo(new TimerSyncMessage(progress, bonus), player);
    }

    public static void sendMoveInput(boolean moving) {
        channel.sendToServer(new MoveInputMessage(moving));
    }
}
