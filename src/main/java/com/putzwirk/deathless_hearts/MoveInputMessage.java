package com.putzwirk.deathless_hearts;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class MoveInputMessage implements IMessage {
    private boolean moving;

    public MoveInputMessage() {
    }

    public MoveInputMessage(boolean moving) {
        this.moving = moving;
    }

    public boolean isMoving() {
        return moving;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        moving = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(moving);
    }
}
