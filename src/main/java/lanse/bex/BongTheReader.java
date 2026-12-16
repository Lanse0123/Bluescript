package lanse.bex;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class BongTheReader {

    public static BongConfiguration readFile(Path bongFile) {
        if (bongFile == null || !Files.isRegularFile(bongFile)) {
            return null;
        }

        Map<String, String> values = new HashMap<>();

        try {
            for (String line : Files.readAllLines(bongFile)) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("//")) {
                    continue;
                }

                int equalsIndex = line.indexOf('=');

                if (equalsIndex == -1) {
                    throw new IllegalArgumentException("Invalid bong entry: " + line);
                }

                String key = line.substring(0, equalsIndex).trim();
                String value = line.substring(equalsIndex + 1).trim();

                if (value.endsWith(",")) {
                    value = value.substring(0, value.length() - 1).trim();
                }

                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }

                if (key.startsWith("\"") && key.endsWith("\"")) {
                    key = key.substring(1, key.length() - 1);
                }

                values.put(key, value);
            }

            return new BongConfiguration(
                    values.getOrDefault("ProjectName", ""),
                    values.getOrDefault("MainFile", ""),
                    values.getOrDefault("IconFile", ""),
                    values.getOrDefault("Author", ""),
                    values.getOrDefault("Description", ""),
                    Boolean.parseBoolean(values.getOrDefault("Obfuscate", "false")),
                    Boolean.parseBoolean(values.getOrDefault("OpenTerminal", "false"))
            );

        } catch (IOException e) {
            throw new RuntimeException("Failed to read bong file: " + bongFile, e);
        }
    }
}
