package com.putzwirk.deathless_hearts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClientStateTest {
    @BeforeEach
    void setUp() {
        ClientState.reset();
    }

    @AfterEach
    void tearDown() {
        ClientState.reset();
    }

    @Test
    void interpolatesBetweenSyncs() {
        ClientState.setTimerSync(10_000L, 0.4F, 0);
        assertEquals(0.0F, ClientState.timerProgress(10_000L), 0.0F);
        assertEquals(0.1F, ClientState.timerProgress(10_250L), 1.0E-6F);
        assertEquals(0.2F, ClientState.timerProgress(10_500L), 1.0E-6F);
        assertEquals(0.3F, ClientState.timerProgress(10_750L), 1.0E-6F);
        assertEquals(0.4F, ClientState.timerProgress(11_000L), 1.0E-6F);
        assertEquals(0.4F, ClientState.timerProgress(12_000L), 0.0F);
        assertEquals(0.0F, ClientState.timerProgress(9_950L), 0.0F);
    }

    @Test
    void snapsOnBonusChange() {
        ClientState.setTimerSync(10_000L, 0.4F, 0);
        ClientState.setTimerSync(10_500L, 0.4F, 1);
        assertEquals(1, ClientState.bonus());
        assertEquals(0.4F, ClientState.timerProgress(10_500L), 0.0F);
        assertEquals(0.4F, ClientState.timerProgress(11_500L), 0.0F);
        assertEquals(0.4F, ClientState.timerProgress(10_500L + 500L), 0.0F);
    }

    @Test
    void snapsOnZeroAndNegativeProgress() {
        ClientState.setTimerSync(10_000L, 0.6F, 0);
        ClientState.setTimerSync(10_400L, 0.0F, 0);
        assertEquals(0.0F, ClientState.timerProgress(10_400L), 0.0F);
        ClientState.setTimerSync(10_000L, 0.6F, 0);
        ClientState.setTimerSync(10_400L, -0.2F, 0);
        assertEquals(-0.2F, ClientState.timerProgress(10_400L), 0.0F);
        assertEquals(-0.2F, ClientState.timerProgress(11_400L), 0.0F);
    }

    @Test
    void snapsOnProgressDecrease() {
        ClientState.setTimerSync(10_000L, 0.8F, 0);
        ClientState.setTimerSync(10_300L, 0.7F, 0);
        assertEquals(0.7F, ClientState.timerProgress(10_300L), 0.0F);
        assertEquals(0.7F, ClientState.timerProgress(10_800L), 0.0F);
    }

    @Test
    void snapUsesToleranceForSmallDecrease() {
        ClientState.setTimerSync(10_000L, 0.8F, 0);
        assertEquals(0.8F, ClientState.timerProgress(11_000L), 0.0F);
        ClientState.setTimerSync(11_000L, 0.7995F, 0);
        assertEquals(0.8F, ClientState.timerProgress(11_000L), 1.0E-6F);
        assertEquals(0.7995F, ClientState.timerProgress(12_000L), 1.0E-6F);
    }

    @Test
    void clampsDurationToMinimum() {
        ClientState.setTimerSync(10_000L, 0.2F, 0);
        ClientState.setTimerSync(10_050L, 0.4F, 0);
        float from = 0.2F * 50.0F / 1000.0F;
        assertEquals(from, ClientState.timerProgress(10_050L), 1.0E-6F);
        assertEquals(from + (0.4F - from) * 0.5F, ClientState.timerProgress(10_050L + 125L), 1.0E-5F);
        float almost = ClientState.timerProgress(10_050L + 249L);
        assertEquals(true, almost > 0.39F && almost < 0.4F);
        assertEquals(0.4F, ClientState.timerProgress(10_050L + 250L), 0.0F);
    }

    @Test
    void clampsDurationToMaximum() {
        ClientState.setTimerSync(10_000L, 0.2F, 0);
        ClientState.setTimerSync(20_000L, 0.4F, 0);
        assertEquals(0.2F, ClientState.timerProgress(20_000L), 0.0F);
        assertEquals(0.3F, ClientState.timerProgress(21_000L), 1.0E-6F);
        float almost = ClientState.timerProgress(21_999L);
        assertEquals(true, almost > 0.39F && almost < 0.4F);
        assertEquals(0.4F, ClientState.timerProgress(22_000L), 0.0F);
    }

    @Test
    void usesActualGapWithinDurationBounds() {
        ClientState.setTimerSync(10_000L, 0.2F, 0);
        ClientState.setTimerSync(10_700L, 0.4F, 0);
        float from = 0.2F * 700.0F / 1000.0F;
        assertEquals(from, ClientState.timerProgress(10_700L), 1.0E-6F);
        assertEquals(from + (0.4F - from) * 0.5F, ClientState.timerProgress(10_700L + 350L), 1.0E-5F);
        assertEquals(0.4F, ClientState.timerProgress(11_400L), 0.0F);
    }

    @Test
    void resetClearsBonusAndProgress() {
        ClientState.setTimerSync(10_000L, 0.5F, 3);
        assertEquals(3, ClientState.bonus());
        ClientState.reset();
        assertEquals(0, ClientState.bonus());
        assertEquals(0.0F, ClientState.timerProgress(10_000L), 0.0F);
        assertEquals(0.0F, ClientState.timerProgress(12_000L), 0.0F);
        ClientState.setTimerSync(50_000L, 0.4F, 0);
        assertEquals(0.0F, ClientState.timerProgress(50_000L), 0.0F);
        assertEquals(0.1F, ClientState.timerProgress(50_250L), 1.0E-6F);
        assertEquals(0.4F, ClientState.timerProgress(51_000L), 1.0E-6F);
    }
}
