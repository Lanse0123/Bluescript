package lanse.bluestone_os;

import lanse.Storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class TomeStorage {
    private static final Logger LOGGER = Logger.getLogger(TomeStorage.class.getName());
    private static final Path TOME_DIR = Storage.DATA_DIR.resolve("tome");
    private static final List<String> PAGES = new ArrayList<>();

    static {
        load();
    }

    public static synchronized int getPageCount() {
        return PAGES.size();
    }

    public static synchronized String getPage(int index) {
        makeSurePageCountIsSizeOf(index + 1);
        return PAGES.get(index);
    }

    public static synchronized void setPage(int index, String contents) {
        makeSurePageCountIsSizeOf(index + 1);
        PAGES.set(index, contents);
        save();
    }

    public static synchronized void makeSurePageCountIsSizeOf(int count) {
        while (PAGES.size() < count) {
            PAGES.add("");
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(TOME_DIR);

            for (int i = 0; i < PAGES.size(); i++) {
                //ah yes, this is probably enough pages
                Path pageFile = TOME_DIR.resolve(String.format("page-%08d.txt", i));
                Files.writeString(pageFile, PAGES.get(i), StandardCharsets.UTF_8);
            }

            try (Stream<Path> files = Files.list(TOME_DIR)) {
                files.filter(path -> path.getFileName().toString().matches("page-\\d+\\.txt")).filter(path -> {
                    String name = path.getFileName().toString();
                    int index = Integer.parseInt(name.substring(5, name.length() - 4));
                    return index >= PAGES.size();
                }).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Could not delete old Tome page.", e);
                    }
                });
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save Tome.", e);
        }
    }

    private static synchronized void load() {
        try {
            Files.createDirectories(TOME_DIR);

            Map<Integer, String> loadedPages = new TreeMap<>();

            try (Stream<Path> files = Files.list(TOME_DIR)) {
                files.filter(path -> path.getFileName().toString().matches("page-\\d+\\.txt")).forEach(path -> {
                    try {
                        String name = path.getFileName().toString();
                        int index = Integer.parseInt(name.substring(5, name.length() - 4));
                        loadedPages.put(index, Files.readString(path, StandardCharsets.UTF_8));
                    } catch (Exception e) {
                        LOGGER.log(Level.WARNING, "Failed to load a Tome page: " + path, e);
                    }
                });
            }

            PAGES.clear();

            if (!loadedPages.isEmpty()) {
                int largestIndex = loadedPages.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);

                for (int i = 0; i <= largestIndex; i++) {
                    PAGES.add(loadedPages.getOrDefault(i, ""));
                }
            }

            makeSurePageCountIsSizeOf(2);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load Tome.", e);
            makeSurePageCountIsSizeOf(2);
        }
    }
}
