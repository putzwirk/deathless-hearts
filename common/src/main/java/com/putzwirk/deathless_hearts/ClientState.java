package com.putzwirk.deathless_hearts;

public class ClientState {
    private static volatile float fromProgress;
    private static volatile float toProgress;
    private static volatile long startMs;
    private static volatile long lastSyncMs;
    private static volatile long durationMs = 1000L;
    private static volatile int bonus;

    public static synchronized void setTimerSync(float progress, int newBonus) {
        long now = System.currentTimeMillis();
        float current = interpolated(now);
        boolean snap = newBonus != bonus || progress <= 0.0F || progress + 0.001F < toProgress;
        if (snap) {
            fromProgress = progress;
            toProgress = progress;
            startMs = now;
            lastSyncMs = now;
            durationMs = 1000L;
        } else {
            if (lastSyncMs != 0L) {
                durationMs = Math.max(250L, Math.min(2000L, now - lastSyncMs));
            }
            fromProgress = current;
            toProgress = progress;
            startMs = now;
            lastSyncMs = now;
        }
        bonus = newBonus;
    }

    public static float timerProgress() {
        return interpolated(System.currentTimeMillis());
    }

    private static float interpolated(long now) {
        float from = fromProgress;
        float to = toProgress;
        long elapsed = now - startMs;
        if (elapsed <= 0L) {
            return from;
        }
        if (elapsed >= durationMs) {
            return to;
        }
        float t = (float) elapsed / (float) durationMs;
        return from + (to - from) * t;
    }

    public static int bonus() {
        return bonus;
    }

    public static synchronized void reset() {
        fromProgress = 0.0F;
        toProgress = 0.0F;
        startMs = 0L;
        lastSyncMs = 0L;
        durationMs = 1000L;
        bonus = 0;
    }
}
