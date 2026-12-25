package com.putzwirk.deathless_hearts;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class MoveInputMessageHandler implements IMessageHandler<MoveInputMessage, IMessage> {
    @Override
    public IMessage onMessage(MoveInputMessage message, MessageContext ctx) {
        EntityPlayerMP player = ctx.getServerHandler().player;
        boolean moving = message.isMoving();
        player.mcServer.addScheduledTask(() -> DeathlessHeartsLogic.onMoveInput(player, moving));
        return null;
    }
}
