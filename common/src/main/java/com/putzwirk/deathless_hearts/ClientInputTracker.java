package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public final class ClientInputTracker {
    private static final int RESEND_INTERVAL_TICKS = 10;
    private static boolean hasSentState;
    private static boolean lastMoving;
    private static int ticksSinceSend;

    private ClientInputTracker() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        GainOverlay.tickSounds();
        if (mc.player == null || mc.getConnection() == null) {
            hasSentState = false;
            lastMoving = false;
            ticksSinceSend = 0;
            ClientState.reset();
            return;
        }
        Options options = mc.options;
        boolean moving = options.keyUp.isDown() || options.keyDown.isDown()
                || options.keyLeft.isDown() || options.keyRight.isDown();
        ticksSinceSend++;
        if (!hasSentState || moving != lastMoving || (moving && ticksSinceSend >= RESEND_INTERVAL_TICKS)) {
            Services.PLATFORM.sendMoveInput(moving);
            hasSentState = true;
            lastMoving = moving;
            ticksSinceSend = 0;
        }
    }

}
