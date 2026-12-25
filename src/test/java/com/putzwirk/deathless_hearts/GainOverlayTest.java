package com.putzwirk.deathless_hearts;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GainOverlayTest {
    @Test
    void animationBoundsAndFades() {
        GainOverlay.showAt(1_000L);
        assertTrue(GainOverlay.animating(1_000L));
        assertEquals(0.0F, GainOverlay.vignetteAlpha(1_000L), 1.0E-6F);
        assertEquals(0.35F, GainOverlay.vignetteAlpha(1_200L), 1.0E-6F);
        assertEquals(0.0F, GainOverlay.vignetteAlpha(2_000L), 1.0E-6F);
        assertFalse(GainOverlay.animating(2_600L));
    }

    @Test
    void ringTimingAndHighlightFade() {
        GainOverlay.showAt(1_000L);
        assertEquals(24.0F, GainOverlay.ringSize(0, 1_000L), 1.0E-4F);
        assertEquals(0.0F, GainOverlay.ringSize(1, 1_100L), 0.0F);
        assertTrue(GainOverlay.ringSize(1, 1_200L) > 24.0F);
        assertEquals(0.0F, GainOverlay.ringAlpha(0, 2_350L), 0.0F);
        assertEquals(0.0F, GainOverlay.highlightFade(1_000L), 1.0E-6F);
        assertEquals(1.0F, GainOverlay.highlightFade(1_400L), 1.0E-6F);
        assertEquals(0.0F, GainOverlay.highlightFade(2_600L), 1.0E-6F);
    }
}
