package com.putzwirk.deathless_hearts;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LangKeysTest {
    private static final Pattern TRANSLATABLE = Pattern.compile("TextComponentTranslation\\(\\s*\"([^\"]+)\"");

    @Test
    void everyTranslatableKeyExistsInEnglishLang() throws IOException {
        Path root = Paths.get("").toAbsolutePath();
        Path langFile = root.resolve("src/main/resources/assets/deathless_hearts/lang/en_us.lang");
        Set<String> langKeys = new HashSet<>();
        for (String line : Files.readAllLines(langFile, StandardCharsets.UTF_8)) {
            int equals = line.indexOf('=');
            if (equals > 0) {
                langKeys.add(line.substring(0, equals));
            }
        }
        Set<String> referenced = new HashSet<>();
        try (Stream<Path> walk = Files.walk(root.resolve("src/main/java"))) {
            for (Path file : (Iterable<Path>) walk.filter(p -> p.toString().endsWith(".java"))::iterator) {
                Matcher matcher = TRANSLATABLE.matcher(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
                while (matcher.find()) {
                    referenced.add(matcher.group(1));
                }
            }
        }
        assertFalse(referenced.isEmpty());
        for (String key : referenced) {
            assertTrue(langKeys.contains(key), "Missing lang key " + key);
        }
    }
}
