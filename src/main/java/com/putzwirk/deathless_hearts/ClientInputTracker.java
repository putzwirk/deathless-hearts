package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

public final class ClientInputTracker {
    private static final int RESEND_INTERVAL_TICKS = 10;

    private static boolean hasSentState;
    private static boolean lastMoving;
    private static int ticksSinceSend;

    private ClientInputTracker() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        GainOverlay.tickSounds();
        if (mc.player == null || mc.getConnection() == null) {
            hasSentState = false;
            lastMoving = false;
            ticksSinceSend = 0;
            ClientState.reset();
            return;
        }
        GameSettings settings = mc.gameSettings;
        boolean moving = settings.keyBindForward.isKeyDown() || settings.keyBindBack.isKeyDown()
                || settings.keyBindLeft.isKeyDown() || settings.keyBindRight.isKeyDown();
        ticksSinceSend++;
        if (!hasSentState || moving != lastMoving || (moving && ticksSinceSend >= RESEND_INTERVAL_TICKS)) {
            DeathlessHeartsNetwork.sendMoveInput(moving);
            hasSentState = true;
            lastMoving = moving;
            ticksSinceSend = 0;
        }
    }
}
