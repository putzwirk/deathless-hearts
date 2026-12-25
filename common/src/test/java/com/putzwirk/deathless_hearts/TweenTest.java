package com.putzwirk.deathless_hearts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TweenTest {
    @Test
    void clamp01Bounds() {
        assertEquals(0.0F, Tween.clamp01(-1.0F), 0.0F);
        assertEquals(0.0F, Tween.clamp01(0.0F), 0.0F);
        assertEquals(0.25F, Tween.clamp01(0.25F), 0.0F);
        assertEquals(1.0F, Tween.clamp01(1.0F), 0.0F);
        assertEquals(1.0F, Tween.clamp01(2.5F), 0.0F);
    }

    @Test
    void easeInOutCubicValues() {
        assertEquals(0.0F, Tween.easeInOutCubic(0.0F), 0.0F);
        assertEquals(0.0625F, Tween.easeInOutCubic(0.25F), 1.0E-6F);
        assertEquals(0.5F, Tween.easeInOutCubic(0.5F), 0.0F);
        assertEquals(0.9375F, Tween.easeInOutCubic(0.75F), 1.0E-6F);
        assertEquals(1.0F, Tween.easeInOutCubic(1.0F), 0.0F);
        assertEquals(0.0F, Tween.easeInOutCubic(-0.5F), 0.0F);
        assertEquals(1.0F, Tween.easeInOutCubic(2.0F), 0.0F);
    }

    @Test
    void easeInOutCubicIsSymmetric() {
        for (int i = 0; i <= 20; i++) {
            float t = i / 20.0F;
            assertEquals(1.0F, Tween.easeInOutCubic(t) + Tween.easeInOutCubic(1.0F - t), 1.0E-5F);
        }
    }

    @Test
    void easeOutExpoValues() {
        assertEquals(0.0F, Tween.easeOutExpo(0.0F), 0.0F);
        assertEquals(0.5F, Tween.easeOutExpo(0.1F), 1.0E-5F);
        assertEquals(0.96875F, Tween.easeOutExpo(0.5F), 1.0E-6F);
        assertEquals(1.0F, Tween.easeOutExpo(1.0F), 0.0F);
        assertEquals(0.0F, Tween.easeOutExpo(-1.0F), 0.0F);
        assertEquals(1.0F, Tween.easeOutExpo(2.0F), 0.0F);
        float previous = -1.0F;
        for (int i = 0; i <= 10; i++) {
            float value = Tween.easeOutExpo(i / 10.0F);
            assertEquals(true, value >= previous);
            previous = value;
        }
    }
}
