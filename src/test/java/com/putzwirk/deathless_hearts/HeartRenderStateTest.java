package com.putzwirk.deathless_hearts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeartRenderStateTest {
    @BeforeEach
    void reset() {
        HeartRenderState.end();
        HeartRenderState.hasHighlight = false;
    }

    @Test
    void noBonusHasNoPurpleRangeOrHighlight() {
        HeartRenderState.begin(10, 50, 10, 20.0F, 0);
        assertTrue(HeartRenderState.active);
        assertEquals(10, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(10, HeartRenderState.purpleEnd);
        assertFalse(HeartRenderState.hasHighlight);
        assertFalse(HeartRenderState.isPurpleSlot(10, 50));
    }

    @Test
    void evenBonusTintsSecondRow() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertEquals(11, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(11, HeartRenderState.purpleEnd);
        assertTrue(HeartRenderState.hasHighlight);
        assertEquals(10, HeartRenderState.highlightX);
        assertEquals(40, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.isPurpleSlot(10, 40));
        assertFalse(HeartRenderState.isPurpleSlot(18, 40));
        assertFalse(HeartRenderState.isPurpleSlot(82, 50));
    }

    @Test
    void oddTieredBoundaryTintsWholeSlot() {
        HeartRenderState.begin(10, 50, 10, 23.0F, 3);
        assertEquals(12, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(12, HeartRenderState.purpleEnd);
        assertTrue(HeartRenderState.isPurpleSlot(10, 40));
        assertTrue(HeartRenderState.isPurpleSlot(18, 40));
        assertFalse(HeartRenderState.isPurpleSlot(10, 50));
    }
}
