package com.putzwirk.deathless_hearts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class TimerBarRendererTest {
    private static final int SEPARATOR = 0xFF10041A;
    private static final int GRADIENT_START = 0xFF2C0A4E;
    private static final int TIP_MIN = 0xFFA63EF0;
    private static final int TIP_MAX = 0xFFBA52F0;
    private static final int TIP_MID = 0xFFB048F0;

    @Test
    void separatorsAcrossMaxWidth() {
        int width = 180;
        for (int i = 0; i <= 179; i++) {
            boolean separator = (i < 89 && i % 10 == 9) || i == 89 || i == 90 || (i > 90 && i % 10 == 0);
            if (i == width - 1) {
                continue;
            }
            int color = TimerBarRenderer.colorAt(i, width, 0.5F);
            if (separator) {
                assertEquals(SEPARATOR, color, "index " + i);
            } else {
                assertNotEquals(SEPARATOR, color, "index " + i);
            }
        }
    }

    @Test
    void separatorsContinueBeyondCenter() {
        int width = 200;
        for (int i = 100; i <= 190; i += 10) {
            assertEquals(SEPARATOR, TimerBarRenderer.colorAt(i, width, 0.5F), "index " + i);
        }
        assertNotEquals(SEPARATOR, TimerBarRenderer.colorAt(99, width, 0.5F));
        assertNotEquals(SEPARATOR, TimerBarRenderer.colorAt(91, width, 0.5F));
    }

    @Test
    void gradientEndpointsAndMidpoint() {
        assertEquals(GRADIENT_START, TimerBarRenderer.colorAt(0, 180, 0.5F));
        assertEquals(0xFF601D99, TimerBarRenderer.colorAt(1, 3, 0.5F));
        assertEquals(GRADIENT_START, TimerBarRenderer.colorAt(0, 2, 0.5F));
        assertEquals(TIP_MID, TimerBarRenderer.colorAt(1, 2, 0.5F));
    }

    @Test
    void tipPulseMinMax() {
        assertEquals(TIP_MIN, TimerBarRenderer.colorAt(9, 10, 0.0F));
        assertEquals(TIP_MAX, TimerBarRenderer.colorAt(9, 10, 1.0F));
        assertEquals(TIP_MID, TimerBarRenderer.colorAt(9, 10, 0.5F));
    }

    @Test
    void tipOverridesSeparatorOnNarrowBars() {
        assertEquals(TIP_MIN, TimerBarRenderer.colorAt(9, 10, 0.0F));
        assertEquals(TIP_MIN, TimerBarRenderer.colorAt(79, 80, 0.0F));
        assertEquals(TIP_MIN, TimerBarRenderer.colorAt(89, 90, 0.0F));
        assertEquals(TIP_MIN, TimerBarRenderer.colorAt(90, 91, 0.0F));
        assertEquals(TIP_MIN, TimerBarRenderer.colorAt(100, 101, 0.0F));
        assertEquals(SEPARATOR, TimerBarRenderer.colorAt(89, 91, 0.0F));
    }

    @Test
    void singlePixelBarIsAllTip() {
        assertEquals(TIP_MAX, TimerBarRenderer.colorAt(0, 1, 1.0F));
    }
}
