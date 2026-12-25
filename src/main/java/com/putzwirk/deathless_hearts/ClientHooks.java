package com.putzwirk.deathless_hearts;

public final class ClientHooks {
    private ClientHooks() {
    }

    public static void showGainAnimation() {
        GainOverlay.show();
    }
}
