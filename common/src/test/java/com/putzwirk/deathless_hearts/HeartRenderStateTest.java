package com.putzwirk.deathless_hearts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HeartRenderStateTest {
    private static final ResourceLocation FULL = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final ResourceLocation HALF = ResourceLocation.withDefaultNamespace("hud/heart/half_blinking");
    private static final ResourceLocation CONTAINER = ResourceLocation.withDefaultNamespace("hud/heart/container");
    private static final ResourceLocation CONTAINER_BLINKING = ResourceLocation.withDefaultNamespace("hud/heart/container_blinking");
    private static final ResourceLocation ABSORBING = ResourceLocation.withDefaultNamespace("hud/heart/absorbing_full");
    private static final ResourceLocation OTHER_PATH = ResourceLocation.withDefaultNamespace("hud/food/full");
    private static final ResourceLocation OTHER_NAMESPACE = ResourceLocation.fromNamespaceAndPath("deathless_hearts", "hud/heart/full");

    @BeforeEach
    void reset() {
        HeartRenderState.end();
    }

    @Test
    void noBonusHasNoPurpleRangeOrHighlight() {
        HeartRenderState.begin(10, 50, 10, 20.0F, 0);
        assertTrue(HeartRenderState.active);
        assertFalse(HeartRenderState.tinted);
        assertEquals(10, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(10, HeartRenderState.purpleEnd);
        assertFalse(HeartRenderState.hasHighlight);
        assertFalse(HeartRenderState.applyTint(FULL, 10, 40));
        assertFalse(HeartRenderState.clearTint());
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
        assertTrue(HeartRenderState.applyTint(FULL, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertFalse(HeartRenderState.applyTint(HALF, 18, 40));
        assertFalse(HeartRenderState.applyTint(FULL, 82, 50));
    }

    @Test
    void oddBonusTintsSingleHalfSlot() {
        HeartRenderState.begin(10, 50, 10, 21.0F, 1);
        assertEquals(11, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(11, HeartRenderState.purpleEnd);
        assertEquals(10, HeartRenderState.highlightX);
        assertEquals(40, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(HALF, 10, 40));
        assertFalse(HeartRenderState.applyTint(HALF, 18, 40));
    }

    @Test
    void tieredMaxHealthModifiers() {
        HeartRenderState.begin(20, 60, 10, 23.0F, 3);
        assertEquals(12, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(12, HeartRenderState.purpleEnd);
        assertEquals(28, HeartRenderState.highlightX);
        assertEquals(50, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(FULL, 20, 50));
        assertTrue(HeartRenderState.applyTint(FULL, 28, 50));
        assertFalse(HeartRenderState.applyTint(FULL, 36, 50));
        assertFalse(HeartRenderState.applyTint(FULL, 92, 60));

        HeartRenderState.begin(20, 60, 10, 24.0F, 3);
        assertEquals(12, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(12, HeartRenderState.purpleEnd);
        assertEquals(28, HeartRenderState.highlightX);
        assertEquals(50, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(FULL, 28, 50));
        assertFalse(HeartRenderState.applyTint(FULL, 36, 50));
    }

    @Test
    void slotBoundsRejectOutOfRangeCoordinates() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertTrue(HeartRenderState.applyTint(FULL, 10, 40));
        assertFalse(HeartRenderState.applyTint(FULL, 2, 40));
        assertFalse(HeartRenderState.applyTint(FULL, 90, 40));
        assertFalse(HeartRenderState.applyTint(FULL, 10, 30));
        assertFalse(HeartRenderState.applyTint(FULL, 10, 50));
        assertFalse(HeartRenderState.applyTint(FULL, 10, 70));
        assertFalse(HeartRenderState.clearTint());
    }

    @Test
    void applyTintSpriteFiltering() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertFalse(HeartRenderState.applyTint(CONTAINER, 10, 40));
        assertFalse(HeartRenderState.applyTint(CONTAINER_BLINKING, 10, 40));
        assertFalse(HeartRenderState.applyTint(ABSORBING, 10, 40));
        assertFalse(HeartRenderState.applyTint(OTHER_PATH, 10, 40));
        assertFalse(HeartRenderState.applyTint(OTHER_NAMESPACE, 10, 40));
        assertTrue(HeartRenderState.applyTint(FULL, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertTrue(HeartRenderState.applyTint(HALF, 10, 40));
        assertTrue(HeartRenderState.clearTint());
    }

    @Test
    void applyTintRequiresActiveNonEmptyRangeAndRowHeight() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        HeartRenderState.end();
        assertFalse(HeartRenderState.active);
        assertFalse(HeartRenderState.applyTint(FULL, 10, 40));

        HeartRenderState.begin(10, 50, 0, 22.0F, 2);
        assertFalse(HeartRenderState.applyTint(FULL, 10, 40));

        HeartRenderState.begin(10, 50, 10, 20.0F, 0);
        assertFalse(HeartRenderState.applyTint(FULL, 10, 40));
    }

    @Test
    void applyTintResetsBeforeEachCheck() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertTrue(HeartRenderState.applyTint(FULL, 10, 40));
        assertTrue(HeartRenderState.tinted);
        assertFalse(HeartRenderState.applyTint(CONTAINER, 10, 40));
        assertFalse(HeartRenderState.tinted);
        assertFalse(HeartRenderState.clearTint());
    }

    @Test
    void highlightWrapsAcrossRows() {
        HeartRenderState.begin(5, 70, 10, 40.0F, 20);
        assertEquals(20, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(20, HeartRenderState.purpleEnd);
        assertEquals(5 + 9 * 8, HeartRenderState.highlightX);
        assertEquals(60, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(FULL, 77, 60));

        HeartRenderState.begin(5, 70, 10, 42.0F, 22);
        assertEquals(21, HeartRenderState.heartCount);
        assertEquals(5, HeartRenderState.highlightX);
        assertEquals(50, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(FULL, 5, 50));
    }

    @Test
    void beginResetsPreviousTintAndHighlight() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertTrue(HeartRenderState.applyTint(FULL, 10, 40));
        HeartRenderState.begin(10, 50, 10, 20.0F, 0);
        assertFalse(HeartRenderState.tinted);
        assertFalse(HeartRenderState.hasHighlight);
        assertFalse(HeartRenderState.applyTint(FULL, 10, 40));
    }

    @Test
    void firstRowPurpleHeartsAreTinted() {
        HeartRenderState.begin(10, 50, 10, 12.0F, 2);
        assertEquals(6, HeartRenderState.heartCount);
        assertEquals(5, HeartRenderState.purpleStart);
        assertEquals(6, HeartRenderState.purpleEnd);
        assertTrue(HeartRenderState.applyTint(FULL, 50, 50));
        assertTrue(HeartRenderState.clearTint());
        assertFalse(HeartRenderState.applyTint(FULL, 42, 50));
    }
}
