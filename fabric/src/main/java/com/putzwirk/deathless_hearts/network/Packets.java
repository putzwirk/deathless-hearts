package com.putzwirk.deathless_hearts.network;

import com.putzwirk.deathless_hearts.Ids;
import net.minecraft.resources.ResourceLocation;

public final class Packets {
    public static final ResourceLocation GAIN = Ids.id("gain");
    public static final ResourceLocation TIMER_SYNC = Ids.id("timer_sync");
    public static final ResourceLocation MOVE_INPUT = Ids.id("move_input");

    private Packets() {
    }
}
