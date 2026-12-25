package com.putzwirk.deathless_hearts;

public final class ClientState {
    private static final long DEFAULT_DURATION_MS = 1000L;
    private static final long MIN_DURATION_MS = 250L;
    private static final long MAX_DURATION_MS = 2000L;

    private static float fromProgress;
    private static float toProgress;
    private static long startMs;
    private static long lastSyncMs;
    private static long durationMs = DEFAULT_DURATION_MS;
    private static int bonus;

    private ClientState() {
    }

    public static void setTimerSync(float progress, int newBonus) {
        setTimerSync(System.currentTimeMillis(), progress, newBonus);
    }

    static void setTimerSync(long now, float progress, int newBonus) {
        float current = interpolated(now);
        boolean snap = newBonus != bonus || progress <= 0.0F || progress + 0.001F < toProgress;
        if (snap) {
            durationMs = DEFAULT_DURATION_MS;
        } else if (lastSyncMs != 0L) {
            durationMs = Math.max(MIN_DURATION_MS, Math.min(MAX_DURATION_MS, now - lastSyncMs));
        }
        fromProgress = snap ? progress : current;
        toProgress = progress;
        startMs = now;
        lastSyncMs = now;
        bonus = newBonus;
    }

    public static float timerProgress() {
        return timerProgress(System.currentTimeMillis());
    }

    static float timerProgress(long now) {
        return interpolated(now);
    }

    private static float interpolated(long now) {
        long elapsed = now - startMs;
        if (elapsed <= 0L) {
            return fromProgress;
        }
        if (elapsed >= durationMs) {
            return toProgress;
        }
        float t = (float) elapsed / (float) durationMs;
        return fromProgress + (toProgress - fromProgress) * t;
    }

    public static int bonus() {
        return bonus;
    }

    public static void reset() {
        fromProgress = 0.0F;
        toProgress = 0.0F;
        startMs = 0L;
        lastSyncMs = 0L;
        durationMs = DEFAULT_DURATION_MS;
        bonus = 0;
    }
}
