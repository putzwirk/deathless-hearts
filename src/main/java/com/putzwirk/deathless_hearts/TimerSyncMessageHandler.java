package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class TimerSyncMessageHandler implements IMessageHandler<TimerSyncMessage, IMessage> {
    @Override
    public IMessage onMessage(TimerSyncMessage message, MessageContext ctx) {
        float progress = message.getProgress();
        int bonus = message.getBonus();
        Minecraft.getMinecraft().addScheduledTask(() -> ClientState.setTimerSync(progress, bonus));
        return null;
    }
}
