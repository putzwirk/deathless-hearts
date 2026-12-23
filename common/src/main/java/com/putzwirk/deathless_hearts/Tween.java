package com.putzwirk.deathless_hearts;

public class Tween {
    public static float clamp01(float v) {
        return v < 0.0f ? 0.0f : Math.min(1.0f, v);
    }

    public static float easeInOutCubic(float t) {
        t = clamp01(t);
        if (t < 0.5f) {
            return 4.0f * t * t * t;
        }
        float u = -2.0f * t + 2.0f;
        return 1.0f - u * u * u / 2.0f;
    }

    public static float easeOutExpo(float t) {
        t = clamp01(t);
        if (t >= 1.0f) {
            return 1.0f;
        }
        return 1.0f - (float) Math.pow(2.0, -10.0f * t);
    }
}
