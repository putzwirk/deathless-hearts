package com.putzwirk.deathless_hearts;

import com.putzwirk.deathless_hearts.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public final class ClientInputTracker {
    private static final int RESEND_INTERVAL_TICKS = 10;
    private static final String VISUAL_TEST_PROPERTY = "deathless_hearts.visualTest";

    private static boolean hasSentState;
    private static boolean lastMoving;
    private static int ticksSinceSend;
    private static boolean visualTestChecked;
    private static boolean visualTestActive;
    private static Method visualTestTick;

    private ClientInputTracker() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        GainOverlay.tickSounds();
        if (runVisualTest(mc)) {
            return;
        }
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

    private static boolean runVisualTest(Minecraft mc) {
        if (!visualTestChecked) {
            visualTestChecked = true;
            visualTestActive = System.getProperty(VISUAL_TEST_PROPERTY) != null;
        }
        if (!visualTestActive) {
            return false;
        }
        if (visualTestTick == null) {
            try {
                visualTestTick = Class.forName("com.putzwirk.deathless_hearts.devtest.VisualTestDriver")
                        .getMethod("tick", Minecraft.class);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Visual test driver is unavailable", exception);
            }
        }
        try {
            visualTestTick.invoke(null, mc);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause() == null ? exception : exception.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(cause);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot invoke visual test driver", exception);
        }
        return true;
    }
}
