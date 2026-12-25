package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class GainOverlay {
    private static final long[] RING_DELAYS_MS = {0L, 150L};
    private static final long RING_DURATION_MS = 1350L;
    private static final long VIGNETTE_FADE_IN_MS = 200L;
    private static final long VIGNETTE_FADE_OUT_MS = 700L;
    private static final long HIGHLIGHT_FADE_IN_MS = 120L;
    private static final long HIGHLIGHT_FADE_OUT_START_MS = 850L;
    private static final long CHIME_AT_MS = 900L;
    private static final long END_MS = 1600L;
    private static final long[] HEARTBEAT_TIMES_MS = {0L, 300L, 600L};
    private static final float[] HEARTBEAT_PITCHES = {0.8F, 0.65F, 0.5F};
    private static final float[] HEARTBEAT_VOLUMES = {0.5F, 0.55F, 0.7F};

    private static volatile long startMs = -1L;
    private static int soundStage;

    private GainOverlay() {
    }

    public static void show() {
        showAt(System.currentTimeMillis());
    }

    static void showAt(long now) {
        startMs = now;
        soundStage = 0;
    }

    public static boolean animating() {
        return animating(System.currentTimeMillis());
    }

    static boolean animating(long now) {
        return elapsed(now) < END_MS;
    }

    public static int ringCount() {
        return RING_DELAYS_MS.length;
    }

    public static float vignetteAlpha() {
        return vignetteAlpha(System.currentTimeMillis());
    }

    static float vignetteAlpha(long now) {
        long ms = elapsed(now);
        if (ms < 0L || ms >= VIGNETTE_FADE_IN_MS + VIGNETTE_FADE_OUT_MS) {
            return 0.0F;
        }
        if (ms < VIGNETTE_FADE_IN_MS) {
            return 0.35F * Tween.easeInOutCubic((float) ms / (float) VIGNETTE_FADE_IN_MS);
        }
        return 0.35F * (1.0F - Tween.easeInOutCubic((float) (ms - VIGNETTE_FADE_IN_MS) / (float) VIGNETTE_FADE_OUT_MS));
    }

    public static float ringSize(int index) {
        return ringSize(index, System.currentTimeMillis());
    }

    static float ringSize(int index, long now) {
        long ms = elapsed(now) - RING_DELAYS_MS[index];
        if (ms < 0L || ms >= RING_DURATION_MS) {
            return 0.0F;
        }
        return 24.0F + 210.0F * Tween.easeOutExpo((float) ms / (float) RING_DURATION_MS);
    }

    public static float ringAlpha(int index) {
        return ringAlpha(index, System.currentTimeMillis());
    }

    static float ringAlpha(int index, long now) {
        long ms = elapsed(now) - RING_DELAYS_MS[index];
        if (ms < 0L || ms >= RING_DURATION_MS) {
            return 0.0F;
        }
        return 0.9F * (1.0F - Tween.easeInOutCubic((float) ms / (float) RING_DURATION_MS));
    }

    public static float highlightFade() {
        return highlightFade(System.currentTimeMillis());
    }

    static float highlightFade(long now) {
        long ms = elapsed(now);
        if (ms < 0L || ms >= END_MS) {
            return 0.0F;
        }
        float fadeIn = ms < HIGHLIGHT_FADE_IN_MS
                ? Tween.easeInOutCubic((float) ms / (float) HIGHLIGHT_FADE_IN_MS)
                : 1.0F;
        float fadeOut = ms <= HIGHLIGHT_FADE_OUT_START_MS
                ? 1.0F
                : 1.0F - Tween.easeInOutCubic(
                        (float) (ms - HIGHLIGHT_FADE_OUT_START_MS) / (float) (END_MS - HIGHLIGHT_FADE_OUT_START_MS));
        return fadeIn * fadeOut;
    }

    public static void tickSounds() {
        long ms = elapsed(System.currentTimeMillis());
        if (ms < 0L) {
            return;
        }
        while (soundStage < HEARTBEAT_TIMES_MS.length && ms >= HEARTBEAT_TIMES_MS[soundStage]) {
            play(SoundEvents.WARDEN_HEARTBEAT, HEARTBEAT_PITCHES[soundStage], HEARTBEAT_VOLUMES[soundStage]);
            soundStage++;
        }
        if (soundStage == HEARTBEAT_TIMES_MS.length && ms >= CHIME_AT_MS) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.4F, 0.25F));
            soundStage++;
        }
    }

    private static void play(SoundEvent event, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event), pitch, volume));
    }

    public static long elapsedMs() {
        return elapsedMs(System.currentTimeMillis());
    }

    static long elapsedMs(long now) {
        return elapsed(now);
    }

    private static long elapsed(long now) {
        if (startMs < 0L) {
            return Long.MAX_VALUE;
        }
        return now - startMs;
    }
}
