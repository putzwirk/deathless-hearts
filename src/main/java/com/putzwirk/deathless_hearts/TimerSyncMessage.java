package com.putzwirk.deathless_hearts;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class TimerSyncMessage implements IMessage {
    private float progress;
    private int bonus;

    public TimerSyncMessage() {
    }

    public TimerSyncMessage(float progress, int bonus) {
        this.progress = progress;
        this.bonus = bonus;
    }

    public float getProgress() {
        return progress;
    }

    public int getBonus() {
        return bonus;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        progress = buf.readFloat();
        bonus = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(progress);
        buf.writeInt(bonus);
    }
}
