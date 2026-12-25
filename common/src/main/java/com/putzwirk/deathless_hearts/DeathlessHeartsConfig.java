package com.putzwirk.deathless_hearts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.putzwirk.deathless_hearts.platform.Services;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class DeathlessHeartsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "deathless_hearts.jsonc";
    private static final String LEGACY_FILE_NAME = "deathless_hearts.json";
    private static final String DEFAULT_TEMPLATE = """
            {
              // Minutes of active playtime before the first bonus heart.
              "baseMinutes": %d,
              // Extra minutes needed per bonus heart already held.
              "minutesPerBonus": %d,
              // Maximum bonus hearts a player can hold.
              "maxBonus": %d,
              // Seconds without WASD input before the timer stops.
              "afkSeconds": %d
            }
            """;
    private static DeathlessHeartsConfig loaded;

    public int baseMinutes = 15;
    public int minutesPerBonus = 3;
    public int maxBonus = 20;
    public int afkSeconds = 60;

    public static DeathlessHeartsConfig get() {
        if (loaded == null) {
            loaded = load();
        }
        return loaded;
    }

    private static DeathlessHeartsConfig load() {
        Path configDir = Services.PLATFORM.getConfigDir();
        Path file = configDir.resolve(FILE_NAME);
        Path legacy = configDir.resolve(LEGACY_FILE_NAME);
        Path source = Files.isRegularFile(file) ? file : Files.isRegularFile(legacy) ? legacy : null;
        if (source != null) {
            try (Reader reader = new StringReader(stripComments(Files.readString(source)))) {
                DeathlessHeartsConfig parsed = GSON.fromJson(reader, DeathlessHeartsConfig.class);
                if (parsed != null && parsed.isValid()) {
                    return parsed;
                }
            } catch (Exception e) {
                Constants.LOG.warn("Could not read {}, using defaults", source, e);
            }
        }
        DeathlessHeartsConfig fresh = new DeathlessHeartsConfig();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                writer.write(DEFAULT_TEMPLATE.formatted(fresh.baseMinutes, fresh.minutesPerBonus, fresh.maxBonus, fresh.afkSeconds));
            }
        } catch (IOException e) {
            Constants.LOG.warn("Could not write default {}", file, e);
        }
        return fresh;
    }

    private static String stripComments(String text) {
        StringBuilder out = new StringBuilder(text.length());
        boolean inString = false;
        boolean escaped = false;
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (inString) {
                out.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                i++;
            } else if (c == '"') {
                inString = true;
                out.append(c);
                i++;
            } else if (c == '/' && i + 1 < text.length() && text.charAt(i + 1) == '/') {
                while (i < text.length() && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < text.length() && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < text.length() && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private boolean isValid() {
        return baseMinutes > 0 && minutesPerBonus >= 0 && maxBonus >= 0 && afkSeconds >= 0;
    }

    public long ticksForBonus(int currentBonus) {
        return (long) (baseMinutes + minutesPerBonus * currentBonus) * 60L * 20L;
    }
}
