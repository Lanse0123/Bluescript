package lanse.bluescript;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class BlueScriptFile {

    public static String read(Path path) throws IOException {
        String filename = path.getFileName().toString();

        if (!filename.toLowerCase(Locale.ROOT).endsWith(".bs")) {
            throw new IllegalArgumentException("Expected a .bs or .BS file: " + filename);
        }

        if (!Files.isRegularFile(path)) {
            throw new IOException("BlueScript file not found: " + path);
        }

        return Files.readString(path, StandardCharsets.UTF_8);
    }
}