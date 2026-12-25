package com.putzwirk.deathless_hearts;

public final class Tween {
    private Tween() {
    }

    public static float clamp01(float value) {
        return value < 0.0F ? 0.0F : Math.min(1.0F, value);
    }

    public static float easeInOutCubic(float t) {
        float clamped = clamp01(t);
        if (clamped < 0.5F) {
            return 4.0F * clamped * clamped * clamped;
        }
        float u = -2.0F * clamped + 2.0F;
        return 1.0F - u * u * u / 2.0F;
    }

    public static float easeOutExpo(float t) {
        float clamped = clamp01(t);
        if (clamped >= 1.0F) {
            return 1.0F;
        }
        return 1.0F - (float) Math.pow(2.0, -10.0F * clamped);
    }
}
