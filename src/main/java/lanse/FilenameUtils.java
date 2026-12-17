package lanse;

import java.nio.file.Path;

public class FilenameUtils {
    public static String extension(Path p) {
        String name = p.getFileName().toString();
        int index = name.lastIndexOf('.');
        if (index >= 0 && index + 1 < name.length()) {
            return name.substring(index + 1);
        }
        return "";
    }
}
