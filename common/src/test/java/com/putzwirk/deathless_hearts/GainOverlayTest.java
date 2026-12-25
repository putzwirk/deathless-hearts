package com.putzwirk.deathless_hearts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GainOverlayTest {
    private static final long START = 100_000L;

    @Test
    void inactiveBeforeShow() {
        GainOverlay.showAt(-1L);
        assertFalse(GainOverlay.animating(1_000L));
        assertEquals(Long.MAX_VALUE, GainOverlay.elapsedMs(1_000L));
        assertEquals(0.0F, GainOverlay.vignetteAlpha(1_000L), 0.0F);
        assertEquals(0.0F, GainOverlay.ringSize(0, 1_000L), 0.0F);
        assertEquals(0.0F, GainOverlay.ringAlpha(0, 1_000L), 0.0F);
        assertEquals(0.0F, GainOverlay.highlightFade(1_000L), 0.0F);
    }

    @Test
    void animationEndBoundary() {
        GainOverlay.showAt(START);
        assertTrue(GainOverlay.animating(START));
        assertTrue(GainOverlay.animating(START + 1_599L));
        assertFalse(GainOverlay.animating(START + 1_600L));
        assertEquals(1_599L, GainOverlay.elapsedMs(START + 1_599L));
        assertEquals(0.0F, GainOverlay.highlightFade(START + 1_600L), 0.0F);
        assertEquals(0.0F, GainOverlay.vignetteAlpha(START + 1_600L), 0.0F);
        assertEquals(0.0F, GainOverlay.ringSize(0, START + 1_600L), 0.0F);
        assertEquals(0.0F, GainOverlay.ringAlpha(0, START + 1_600L), 0.0F);
    }

    @Test
    void vignetteFadeInAndOut() {
        GainOverlay.showAt(START);
        assertEquals(0.0F, GainOverlay.vignetteAlpha(START), 0.0F);
        assertEquals(0.175F, GainOverlay.vignetteAlpha(START + 100L), 1.0E-6F);
        assertEquals(0.35F, GainOverlay.vignetteAlpha(START + 200L), 1.0E-6F);
        assertEquals(0.175F, GainOverlay.vignetteAlpha(START + 550L), 1.0E-6F);
        assertTrue(GainOverlay.vignetteAlpha(START + 800L) > 0.0F);
        assertEquals(0.0F, GainOverlay.vignetteAlpha(START + 900L), 0.0F);
        assertEquals(0.0F, GainOverlay.vignetteAlpha(START + 1_000L), 0.0F);
    }

    @Test
    void ringTimingAndDelays() {
        GainOverlay.showAt(START);
        assertEquals(2, GainOverlay.ringCount());
        assertEquals(24.0F, GainOverlay.ringSize(0, START), 1.0E-5F);
        assertEquals(0.9F, GainOverlay.ringAlpha(0, START), 1.0E-6F);
        assertEquals(0.0F, GainOverlay.ringSize(1, START), 0.0F);
        assertEquals(0.0F, GainOverlay.ringSize(1, START + 149L), 0.0F);
        assertEquals(24.0F, GainOverlay.ringSize(1, START + 150L), 1.0E-5F);
        assertEquals(0.9F, GainOverlay.ringAlpha(1, START + 150L), 1.0E-6F);
        assertEquals(0.45F, GainOverlay.ringAlpha(0, START + 675L), 1.0E-5F);
        assertEquals(24.0F + 210.0F * Tween.easeOutExpo(150.0F / 1_350.0F),
                GainOverlay.ringSize(0, START + 150L), 1.0E-4F);
        assertTrue(GainOverlay.ringSize(0, START + 1_349L) > 0.0F);
        assertTrue(GainOverlay.ringAlpha(0, START + 1_200L) > 0.0F);
        assertEquals(0.0F, GainOverlay.ringSize(0, START + 1_350L), 0.0F);
        assertEquals(0.0F, GainOverlay.ringAlpha(0, START + 1_350L), 0.0F);
        assertTrue(GainOverlay.ringSize(1, START + 1_499L) > 0.0F);
        assertEquals(0.0F, GainOverlay.ringSize(1, START + 1_500L), 0.0F);
        assertEquals(0.0F, GainOverlay.ringAlpha(1, START + 1_500L), 0.0F);
    }

    @Test
    void highlightFadeBoundaries() {
        GainOverlay.showAt(START);
        assertEquals(0.0F, GainOverlay.highlightFade(START), 0.0F);
        assertEquals(0.5F, GainOverlay.highlightFade(START + 60L), 1.0E-6F);
        assertEquals(1.0F, GainOverlay.highlightFade(START + 120L), 0.0F);
        assertEquals(1.0F, GainOverlay.highlightFade(START + 850L), 0.0F);
        assertEquals(0.5F, GainOverlay.highlightFade(START + 1_225L), 1.0E-5F);
        assertTrue(GainOverlay.highlightFade(START + 1_500L) > 0.0F);
        assertEquals(0.0F, GainOverlay.highlightFade(START + 1_600L), 0.0F);
    }

    @Test
    void showRestartsTimeline() {
        GainOverlay.showAt(START);
        assertTrue(GainOverlay.highlightFade(START + 500L) == 1.0F);
        long second = START + 2_000L;
        GainOverlay.showAt(second);
        assertEquals(0L, GainOverlay.elapsedMs(second));
        assertEquals(0.0F, GainOverlay.highlightFade(second), 0.0F);
        assertEquals(0.0F, GainOverlay.vignetteAlpha(second), 0.0F);
        assertEquals(24.0F, GainOverlay.ringSize(0, second), 1.0E-5F);
        assertEquals(0.0F, GainOverlay.ringSize(1, second), 0.0F);
    }
}
