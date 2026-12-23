package com.putzwirk.deathless_hearts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.putzwirk.deathless_hearts.platform.Services;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class DeathlessHeartsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "deathless_hearts.json";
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
        Path file = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                DeathlessHeartsConfig parsed = GSON.fromJson(reader, DeathlessHeartsConfig.class);
                if (parsed != null && parsed.isValid()) {
                    return parsed;
                }
            } catch (Exception e) {
                Constants.LOG.warn("Could not read {}, using defaults", file, e);
            }
        }
        DeathlessHeartsConfig fresh = new DeathlessHeartsConfig();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(fresh, writer);
            }
        } catch (IOException e) {
            Constants.LOG.warn("Could not write default {}", file, e);
        }
        return fresh;
    }

    private boolean isValid() {
        return baseMinutes > 0 && minutesPerBonus >= 0 && maxBonus >= 0 && afkSeconds >= 0;
    }

    public long ticksForBonus(int currentBonus) {
        return (long) (baseMinutes + minutesPerBonus * currentBonus) * 60L * 20L;
    }
}
