package com.putzwirk.deathless_hearts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HeartRenderStateTest {
    private static final ResourceLocation ICONS = HeartRenderState.ICONS_TEXTURE;
    private static final ResourceLocation OTHER_TEXTURE = new ResourceLocation("minecraft", "textures/gui/icons2.png");
    private static final ResourceLocation OTHER_NAMESPACE = new ResourceLocation("deathless_hearts", "textures/gui/icons.png");
    private static final int FULL = 52;
    private static final int HALF = 61;
    private static final int POISONED = 88;
    private static final int WITHERED = 124;
    private static final int FROZEN = 178;
    private static final int FROZEN_HALF = 187;
    private static final int CONTAINER = 16;
    private static final int CONTAINER_HIGHLIGHT = 25;
    private static final int ABSORBING = 160;
    private static final int ABSORBING_HALF = 169;
    private static final int OTHER_ICON = 0;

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
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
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
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertFalse(HeartRenderState.applyTint(ICONS, HALF, 18, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 82, 50));
    }

    @Test
    void oddBonusTintsSingleHalfSlot() {
        HeartRenderState.begin(10, 50, 10, 21.0F, 1);
        assertEquals(11, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(11, HeartRenderState.purpleEnd);
        assertEquals(10, HeartRenderState.highlightX);
        assertEquals(40, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(ICONS, HALF, 10, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, HALF, 18, 40));
    }

    @Test
    void tieredMaxHealthModifiers() {
        HeartRenderState.begin(20, 60, 10, 23.0F, 3);
        assertEquals(12, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(12, HeartRenderState.purpleEnd);
        assertEquals(28, HeartRenderState.highlightX);
        assertEquals(50, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 20, 50));
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 28, 50));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 36, 50));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 92, 60));

        HeartRenderState.begin(20, 60, 10, 24.0F, 3);
        assertEquals(12, HeartRenderState.heartCount);
        assertEquals(10, HeartRenderState.purpleStart);
        assertEquals(12, HeartRenderState.purpleEnd);
        assertEquals(28, HeartRenderState.highlightX);
        assertEquals(50, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 28, 50));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 36, 50));
    }

    @Test
    void slotBoundsRejectOutOfRangeCoordinates() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 2, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 90, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 30));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 50));
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 70));
        assertFalse(HeartRenderState.clearTint());
    }

    @Test
    void applyTintTextureAndOffsetFiltering() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertFalse(HeartRenderState.applyTint(ICONS, CONTAINER, 10, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, CONTAINER_HIGHLIGHT, 10, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, ABSORBING, 10, 40));
        assertFalse(HeartRenderState.applyTint(ICONS, OTHER_ICON, 10, 40));
        assertFalse(HeartRenderState.applyTint(OTHER_TEXTURE, FULL, 10, 40));
        assertTrue(HeartRenderState.applyTint(ICONS, POISONED, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertTrue(HeartRenderState.applyTint(ICONS, WITHERED, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertTrue(HeartRenderState.applyTint(ICONS, FROZEN, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertTrue(HeartRenderState.applyTint(ICONS, FROZEN_HALF, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertFalse(HeartRenderState.applyTint(OTHER_NAMESPACE, FULL, 10, 40));
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
        assertTrue(HeartRenderState.clearTint());
        assertTrue(HeartRenderState.applyTint(ICONS, HALF, 10, 40));
        assertTrue(HeartRenderState.clearTint());
    }

    @Test
    void applyTintRequiresActiveNonEmptyRangeAndRowHeight() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        HeartRenderState.end();
        assertFalse(HeartRenderState.active);
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 40));

        HeartRenderState.begin(10, 50, 0, 22.0F, 2);
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 40));

        HeartRenderState.begin(10, 50, 10, 20.0F, 0);
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
    }

    @Test
    void applyTintResetsBeforeEachCheck() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
        assertTrue(HeartRenderState.tinted);
        assertFalse(HeartRenderState.applyTint(ICONS, CONTAINER, 10, 40));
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
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 77, 60));

        HeartRenderState.begin(5, 70, 10, 42.0F, 22);
        assertEquals(21, HeartRenderState.heartCount);
        assertEquals(5, HeartRenderState.highlightX);
        assertEquals(50, HeartRenderState.highlightY);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 5, 50));
    }

    @Test
    void beginResetsPreviousTintAndHighlight() {
        HeartRenderState.begin(10, 50, 10, 22.0F, 2);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
        HeartRenderState.begin(10, 50, 10, 20.0F, 0);
        assertFalse(HeartRenderState.tinted);
        assertFalse(HeartRenderState.hasHighlight);
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 10, 40));
    }

    @Test
    void firstRowPurpleHeartsAreTinted() {
        HeartRenderState.begin(10, 50, 10, 12.0F, 2);
        assertEquals(6, HeartRenderState.heartCount);
        assertEquals(5, HeartRenderState.purpleStart);
        assertEquals(6, HeartRenderState.purpleEnd);
        assertTrue(HeartRenderState.applyTint(ICONS, FULL, 50, 50));
        assertTrue(HeartRenderState.clearTint());
        assertFalse(HeartRenderState.applyTint(ICONS, FULL, 42, 50));
    }
}
