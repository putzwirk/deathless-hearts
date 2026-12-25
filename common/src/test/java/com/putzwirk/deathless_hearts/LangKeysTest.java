package com.putzwirk.deathless_hearts;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LangKeysTest {
    private static final Pattern TRANSLATABLE = Pattern.compile("Component\\.translatable\\(\\s*\"([^\"]+)\"");

    @Test
    void everyTranslatableKeyExistsInEnglishLang() throws IOException {
        Path root = projectRoot();
        Path langFile = root.resolve("common/src/main/resources/assets/deathless_hearts/lang/en_us.json");
        JsonObject lang = JsonParser.parseString(Files.readString(langFile)).getAsJsonObject();
        Set<String> langKeys = lang.keySet();

        Map<String, List<String>> references = new TreeMap<>();
        for (String module : List.of("common", "fabric", "neoforge")) {
            Path sourceRoot = root.resolve(module).resolve("src/main/java");
            List<Path> files = new ArrayList<>();
            try (Stream<Path> walk = Files.walk(sourceRoot)) {
                walk.filter(path -> path.toString().endsWith(".java")).sorted().forEach(files::add);
            }
            for (Path file : files) {
                Matcher matcher = TRANSLATABLE.matcher(Files.readString(file));
                while (matcher.find()) {
                    String key = matcher.group(1);
                    references.computeIfAbsent(key, ignored -> new ArrayList<>())
                            .add(root.relativize(file).toString());
                }
            }
        }

        assertFalse(references.isEmpty(), "No Component.translatable keys found");
        for (Map.Entry<String, List<String>> reference : references.entrySet()) {
            assertTrue(langKeys.contains(reference.getKey()),
                    "Missing lang key '" + reference.getKey() + "' referenced by " + reference.getValue());
        }
    }

    private static Path projectRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.isDirectory(dir.resolve("common/src/main/java"))
                    && Files.isDirectory(dir.resolve("fabric/src/main/java"))
                    && Files.isDirectory(dir.resolve("neoforge/src/main/java"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Could not locate project root from " + Path.of("").toAbsolutePath());
    }
}
