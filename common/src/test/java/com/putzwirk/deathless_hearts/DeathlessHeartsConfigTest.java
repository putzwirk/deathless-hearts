package com.putzwirk.deathless_hearts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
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
        String contents = Files.readString(file);
        assertTrue(contents.contains("// Minutes of active playtime before the first bonus heart."));
        assertTrue(contents.contains("// Extra minutes needed per bonus heart already held."));
        assertTrue(contents.contains("// Maximum bonus hearts a player can hold."));
        assertTrue(contents.contains("// Seconds without WASD input before the timer stops."));
        assertTrue(contents.contains("\"baseMinutes\": 15"));
        assertTrue(contents.contains("\"minutesPerBonus\": 3"));
        assertTrue(contents.contains("\"maxBonus\": 20"));
        assertTrue(contents.contains("\"afkSeconds\": 60"));

        assertDefaults(DeathlessHeartsConfig.load(configDir));
    }

    @Test
    void stripsCommentsButKeepsCommentMarkersInsideStrings() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Files.writeString(configDir.resolve("deathless_hearts.jsonc"), """
                {
                  // line comment with "quotes" and // nested
                  "baseMinutes": /* inline block */ 9,
                  "minutesPerBonus": 2, // trailing comment
                  "maxBonus": /* multi
                     line */ 7,
                  "afkSeconds": 30,
                  "url": "https://example.com/a//b/*c*/",
                  "quoted": "a \\"//\\" b"
                }
                """);

        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);

        assertEquals(9, config.baseMinutes);
        assertEquals(2, config.minutesPerBonus);
        assertEquals(7, config.maxBonus);
        assertEquals(30, config.afkSeconds);
    }

    @Test
    void fallsBackToLegacyJsonFile() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Files.writeString(configDir.resolve("deathless_hearts.json"), """
                {
                  "baseMinutes": 4,
                  "minutesPerBonus": 1,
                  "maxBonus": 5,
                  "afkSeconds": 12
                }
                """);

        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);

        assertEquals(4, config.baseMinutes);
        assertEquals(1, config.minutesPerBonus);
        assertEquals(5, config.maxBonus);
        assertEquals(12, config.afkSeconds);
        assertFalse(Files.exists(configDir.resolve("deathless_hearts.jsonc")));
    }

    @Test
    void prefersJsoncOverLegacyJson() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Files.writeString(configDir.resolve("deathless_hearts.json"), """
                {"baseMinutes": 4, "minutesPerBonus": 1, "maxBonus": 5, "afkSeconds": 12}
                """);
        Files.writeString(configDir.resolve("deathless_hearts.jsonc"), """
                {"baseMinutes": 6, "minutesPerBonus": 1, "maxBonus": 5, "afkSeconds": 12}
                """);

        assertEquals(6, DeathlessHeartsConfig.load(configDir).baseMinutes);
    }

    @Test
    void rejectsInvalidValuesWithoutOverwritingFile() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Path file = configDir.resolve("deathless_hearts.jsonc");
        String[] invalidConfigs = {
                "{\"baseMinutes\": 0, \"minutesPerBonus\": 3, \"maxBonus\": 20, \"afkSeconds\": 60}",
                "{\"baseMinutes\": -5, \"minutesPerBonus\": 3, \"maxBonus\": 20, \"afkSeconds\": 60}",
                "{\"baseMinutes\": 15, \"minutesPerBonus\": -1, \"maxBonus\": 20, \"afkSeconds\": 60}",
                "{\"baseMinutes\": 15, \"minutesPerBonus\": 3, \"maxBonus\": -1, \"afkSeconds\": 60}",
                "{\"baseMinutes\": 15, \"minutesPerBonus\": 3, \"maxBonus\": 20, \"afkSeconds\": -1}"
        };

        for (String invalid : invalidConfigs) {
            Files.writeString(file, invalid);

            DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);

            assertDefaults(config);
            assertEquals(invalid, Files.readString(file));
        }
    }

    @Test
    void rejectsMalformedJsonWithoutOverwritingFile() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Path file = configDir.resolve("deathless_hearts.jsonc");
        String malformed = "{ \"baseMinutes\": 15, \"minutesPerBonus\": ";
        Files.writeString(file, malformed);

        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);

        assertDefaults(config);
        assertEquals(malformed, Files.readString(file));
    }

    @Test
    void computesTicksForBonusWithLongArithmetic() {
        DeathlessHeartsConfig config = new DeathlessHeartsConfig();

        assertEquals(18_000L, config.ticksForBonus(0));
        assertEquals(21_600L, config.ticksForBonus(1));
        assertEquals(90_000L, config.ticksForBonus(20));

        config.baseMinutes = 7;
        config.minutesPerBonus = 0;
        assertEquals(8_400L, config.ticksForBonus(100));

        config.baseMinutes = Integer.MAX_VALUE;
        assertEquals((long) Integer.MAX_VALUE * 1_200L, config.ticksForBonus(0));

        config.baseMinutes = 100_000;
        config.minutesPerBonus = 100_000;
        assertEquals(120_120_000_000L, config.ticksForBonus(1_000));
    }

    private static void assertDefaults(DeathlessHeartsConfig config) {
        assertEquals(15, config.baseMinutes);
        assertEquals(3, config.minutesPerBonus);
        assertEquals(20, config.maxBonus);
        assertEquals(60, config.afkSeconds);
    }

    @Test
    void migratesLegacyAfkGraceMinutes() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Path legacy = configDir.resolve("deathless_hearts.json");
        Files.writeString(legacy, """
                {
                  "baseMinutes": 9,
                  "minutesPerBonus": 2,
                  "maxBonus": 12,
                  "afkGraceMinutes": 5
                }
                """);

        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);

        assertEquals(9, config.baseMinutes);
        assertEquals(2, config.minutesPerBonus);
        assertEquals(12, config.maxBonus);
        assertEquals(300, config.afkSeconds);
    }

    @Test
    void rejectsBonusAboveVanillaHealthCap() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);
        Path file = configDir.resolve("deathless_hearts.jsonc");
        Files.writeString(file, "{ \"maxBonus\": 1005 }");

        DeathlessHeartsConfig config = DeathlessHeartsConfig.load(configDir);

        assertDefaults(config);
    }
}
