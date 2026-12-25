package com.putzwirk.deathless_hearts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeathlessHeartsConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void createsDefaultJsoncTemplateWithComments() throws IOException {
        Path configDir = tempDir.resolve("config");
        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);
        assertDefaults(config);
        Path file = configDir.resolve("deathless_hearts.jsonc");
        assertTrue(Files.isRegularFile(file));
        assertFalse(Files.exists(configDir.resolve("deathless_hearts.json")));
        String contents = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(contents.contains("// Minutes of active playtime before the first bonus heart."));
        assertTrue(contents.contains("// Extra minutes needed per bonus heart already held."));
        assertTrue(contents.contains("// Maximum bonus hearts a player can hold."));
        assertTrue(contents.contains("// Seconds without WASD input before the timer stops."));
    }

    @Test
    void parsesJsoncAndLegacyFallback() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Path legacy = configDir.resolve("deathless_hearts.json");
        Files.write(legacy, ("{ \"baseMinutes\": 9, \"minutesPerBonus\": 2, \"maxBonus\": 12, \"afkSeconds\": 30 }").getBytes(StandardCharsets.UTF_8));
        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);
        assertEquals(9, config.baseMinutes);
        assertEquals(2, config.minutesPerBonus);
        assertEquals(12, config.maxBonus);
        assertEquals(30, config.afkSeconds);
        assertEquals(9L * 1200L, config.ticksForBonus(0));
        assertEquals((9L + 2L * 3L) * 1200L, config.ticksForBonus(3));
    }

    @Test
    void rejectsInvalidValuesAndCapsBonus() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Path file = configDir.resolve("deathless_hearts.jsonc");
        Files.write(file, "{ \"maxBonus\": 1005 }".getBytes(StandardCharsets.UTF_8));
        assertDefaults(DeathlessHeartsConfig.load(configDir));
        Files.write(file, "{ \"baseMinutes\": 0 }".getBytes(StandardCharsets.UTF_8));
        assertDefaults(DeathlessHeartsConfig.load(configDir));
        Files.write(file, ("{\n // comment with \"quotes\" and // nested\n \"baseMinutes\": /* inline */ 9,\n \"minutesPerBonus\": 2,\n \"maxBonus\": 12,\n \"afkSeconds\": 45\n}").getBytes(StandardCharsets.UTF_8));
        DeathlessHeartsConfig parsed = DeathlessHeartsConfig.load(configDir);
        assertEquals(9, parsed.baseMinutes);
        assertEquals(45, parsed.afkSeconds);
    }

    private static void assertDefaults(DeathlessHeartsConfig config) {
        assertEquals(15, config.baseMinutes);
        assertEquals(3, config.minutesPerBonus);
        assertEquals(20, config.maxBonus);
        assertEquals(60, config.afkSeconds);
    }
}
