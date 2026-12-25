package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class GainMessageHandler implements IMessageHandler<GainMessage, IMessage> {
    @Override
    public IMessage onMessage(GainMessage message, MessageContext ctx) {
        Minecraft.getMinecraft().addScheduledTask(ClientHooks::showGainAnimation);
        return null;
    }
}
