package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class GainOverlay {
    private static final long[] RING_AT_MS = {0L, 150L};
    private static final long RING_MS = 1350L;
    private static final long VIGNETTE_IN_MS = 200L;
    private static final long VIGNETTE_HOLD_MS = 700L;
    private static final long HIGHLIGHT_FADE_IN_MS = 120L;
    private static final long HIGHLIGHT_FADE_OUT_START_MS = 850L;
    private static final long CHIME_AT_MS = 900L;
    private static final long END_MS = 1600L;

    private static volatile long startMs = -1;
    private static int soundStage = 0;

    public static void show() {
        startMs = System.currentTimeMillis();
        soundStage = 0;
    }

    public static boolean animating() {
        return elapsed() < END_MS;
    }

    public static float vignetteAlpha() {
        long ms = elapsed();
        if (ms < 0 || ms >= VIGNETTE_IN_MS + VIGNETTE_HOLD_MS) {
            return 0.0f;
        }
        if (ms < VIGNETTE_IN_MS) {
            return 0.35f * Tween.easeInOutCubic((float) ms / (float) VIGNETTE_IN_MS);
        }
        return 0.35f * (1.0f - Tween.easeInOutCubic((float) (ms - VIGNETTE_IN_MS) / (float) VIGNETTE_HOLD_MS));
    }

    public static float ringSize(int index) {
        long ms = elapsed() - RING_AT_MS[index];
        if (ms < 0 || ms >= RING_MS) {
            return 0.0f;
        }
        return 24.0f + 210.0f * Tween.easeOutExpo((float) ms / (float) RING_MS);
    }

    public static float ringAlpha(int index) {
        long ms = elapsed() - RING_AT_MS[index];
        if (ms < 0 || ms >= RING_MS) {
            return 0.0f;
        }
        float p = (float) ms / (float) RING_MS;
        return 0.9f * (1.0f - Tween.easeInOutCubic(p));
    }

    public static float highlightFade() {
        long ms = elapsed();
        if (ms < 0 || ms >= END_MS) {
            return 0.0f;
        }
        float fadeIn = ms < HIGHLIGHT_FADE_IN_MS
                ? Tween.easeInOutCubic((float) ms / (float) HIGHLIGHT_FADE_IN_MS)
                : 1.0f;
        float fadeOut = ms <= HIGHLIGHT_FADE_OUT_START_MS
                ? 1.0f
                : 1.0f - Tween.easeInOutCubic(
                        (float) (ms - HIGHLIGHT_FADE_OUT_START_MS) / (float) (END_MS - HIGHLIGHT_FADE_OUT_START_MS));
        return fadeIn * fadeOut;
    }

    public static void tickSounds() {
        long ms = elapsed();
        if (ms < 0) {
            return;
        }
        if (soundStage == 0 && ms >= 0) {
            play(SoundEvents.WARDEN_HEARTBEAT, 0.8f, 0.5f);
            soundStage = 1;
        }
        if (soundStage == 1 && ms >= 300) {
            play(SoundEvents.WARDEN_HEARTBEAT, 0.65f, 0.55f);
            soundStage = 2;
        }
        if (soundStage == 2 && ms >= 600) {
            play(SoundEvents.WARDEN_HEARTBEAT, 0.5f, 0.7f);
            soundStage = 3;
        }
        if (soundStage == 3 && ms >= CHIME_AT_MS) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.4f));
            soundStage = 4;
        }
    }

    private static void play(net.minecraft.sounds.SoundEvent event, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, volume));
    }

    public static long elapsedMs() {
        return elapsed();
    }

    private static long elapsed() {
        if (startMs < 0) {
            return Long.MAX_VALUE;
        }
        return System.currentTimeMillis() - startMs;
    }
}
