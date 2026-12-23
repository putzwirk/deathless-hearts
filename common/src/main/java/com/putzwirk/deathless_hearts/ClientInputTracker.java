package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public class ClientInputTracker {
    private static Boolean lastMoving;
    private static int ticksSinceSend;

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            lastMoving = null;
            ticksSinceSend = 0;
            ClientState.reset();
            return;
        }
        Options options = mc.options;
        boolean moving = options.keyUp.isDown() || options.keyDown.isDown()
                || options.keyLeft.isDown() || options.keyRight.isDown();
        ticksSinceSend++;
        if (lastMoving == null || moving != lastMoving || (moving && ticksSinceSend >= 20)) {
            Services.PLATFORM.sendMoveInput(moving);
            lastMoving = moving;
            ticksSinceSend = 0;
        }
    }
}
