package com.putzwirk.deathless_hearts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.common.Loader;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class DeathlessHeartsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "deathless_hearts.jsonc";
    private static final String LEGACY_FILE_NAME = "deathless_hearts.json";
    private static final int MAX_SUPPORTED_BONUS = 1004;
    private static final String DEFAULT_TEMPLATE = "{\n"
            + "  // Minutes of active playtime before the first bonus heart.\n"
            + "  \"baseMinutes\": %d,\n"
            + "  // Extra minutes needed per bonus heart already held.\n"
            + "  \"minutesPerBonus\": %d,\n"
            + "  // Maximum bonus hearts a player can hold.\n"
            + "  \"maxBonus\": %d,\n"
            + "  // Seconds without WASD input before the timer stops.\n"
            + "  \"afkSeconds\": %d\n"
            + "}\n";
    private static volatile DeathlessHeartsConfig loaded;

    public int baseMinutes = 15;
    public int minutesPerBonus = 3;
    public int maxBonus = 20;
    public int afkSeconds = 60;

    public static DeathlessHeartsConfig get() {
        DeathlessHeartsConfig config = loaded;
        if (config != null) {
            return config;
        }
        synchronized (DeathlessHeartsConfig.class) {
            if (loaded == null) {
                loaded = load(Loader.instance().getConfigDir().toPath());
            }
            return loaded;
        }
    }

    static DeathlessHeartsConfig load(Path configDir) {
        Path file = configDir.resolve(FILE_NAME);
        Path legacy = configDir.resolve(LEGACY_FILE_NAME);
        Path source = Files.isRegularFile(file) ? file : Files.isRegularFile(legacy) ? legacy : null;
        if (source != null) {
            String contents;
            try {
                contents = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
            } catch (IOException e) {
                Constants.LOG.warn("Could not read {}, using defaults", source, e);
                return new DeathlessHeartsConfig();
            }
            try (Reader reader = new StringReader(stripComments(contents))) {
                DeathlessHeartsConfig parsed = GSON.fromJson(reader, DeathlessHeartsConfig.class);
                if (parsed != null && parsed.isValid()) {
                    return parsed;
                }
            } catch (Exception e) {
                Constants.LOG.warn("Could not parse {}, using defaults", source, e);
                return new DeathlessHeartsConfig();
            }
            Constants.LOG.warn("Ignoring invalid values in {}, using defaults", source);
            return new DeathlessHeartsConfig();
        }
        DeathlessHeartsConfig fresh = new DeathlessHeartsConfig();
        try {
            Files.createDirectories(file.getParent());
            String text = String.format(Locale.ROOT, DEFAULT_TEMPLATE, fresh.baseMinutes, fresh.minutesPerBonus, fresh.maxBonus, fresh.afkSeconds);
            Files.write(file, text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Constants.LOG.warn("Could not write default {}", file, e);
        }
        return fresh;
    }

    private static String stripComments(String text) {
        StringBuilder out = new StringBuilder(text.length());
        boolean inString = false;
        boolean escaped = false;
        int index = 0;
        while (index < text.length()) {
            char current = text.charAt(index);
            if (inString) {
                out.append(current);
                if (escaped) {
                    escaped = false;
                } else if (current == '\\') {
                    escaped = true;
                } else if (current == '"') {
                    inString = false;
                }
                index++;
            } else if (current == '"') {
                inString = true;
                out.append(current);
                index++;
            } else if (current == '/' && index + 1 < text.length() && text.charAt(index + 1) == '/') {
                index += 2;
                while (index < text.length() && text.charAt(index) != '\n') {
                    index++;
                }
            } else if (current == '/' && index + 1 < text.length() && text.charAt(index + 1) == '*') {
                index += 2;
                while (index + 1 < text.length() && !(text.charAt(index) == '*' && text.charAt(index + 1) == '/')) {
                    index++;
                }
                index += 2;
            } else {
                out.append(current);
                index++;
            }
        }
        return out.toString();
    }

    private boolean isValid() {
        return baseMinutes > 0 && minutesPerBonus >= 0 && maxBonus >= 0 && maxBonus <= MAX_SUPPORTED_BONUS && afkSeconds >= 0;
    }

    public long ticksForBonus(int currentBonus) {
        long minutes = (long) baseMinutes + (long) minutesPerBonus * currentBonus;
        if (minutes > Long.MAX_VALUE / 1200L) {
            return Long.MAX_VALUE;
        }
        return minutes * 1200L;
    }
}
