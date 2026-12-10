package lanse;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.Path;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse
 * <br><br>
 * This class is responsible for saving and loading the Settings of BluestoneOS to the config directory. **/
public class Settings {

    private static final Path SETTINGS_PATH = Path.of(Storage.projectDirectories.configDir, "settings.json");

    private static final int MAX_RECENT_PROJECTS = 50;
    private static List<String> recentProjects = new ArrayList<>();

    //TODO - most of this stuff was copy pasted from bonk and isnt needed
    private static boolean extraDebugStuff = false;
    private static boolean drawCoords;
    private static boolean drawFPS;
    private static boolean outlineText;
    private static String currentSkin;
    private static String headlessServerName; // only for the headless server
    private static float volume;
    private static float zoomPercent;
    private static boolean drawChunkBorders;
    private static boolean directTargeting = false; // not a persistent setting
    private static boolean loadingAnimation;
    private static boolean fullscreen;

    public static void loadSettings() {
        if (Files.exists(SETTINGS_PATH)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(SETTINGS_PATH.toFile()))) {

                StringBuilder jsonContent = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    jsonContent.append(line);
                }

                JSONObject json = new JSONObject(jsonContent.toString());
                volume = json.optFloat("volume", 1f);
                drawFPS = json.optBoolean("drawFPS", false);
                headlessServerName = json.optString("headlessServerName");
                zoomPercent = json.optFloat("zoomPercent", 1f);
                drawCoords = json.optBoolean("drawCoords", true);
                currentSkin = json.optString("currentSkin", null);
                outlineText = json.optBoolean("outlineText", true);
                drawChunkBorders = json.optBoolean("drawChunkBorders", false);
                fullscreen = json.optBoolean("fullscreen", false);
                loadingAnimation = json.optBoolean("loadingAnimation", true);

                recentProjects.clear();
                JSONArray recentArray = json.optJSONArray("recentProjects");
                if (recentArray != null) {
                    for (int i = 0; i < recentArray.length(); i++) {
                        recentProjects.add(recentArray.optString(i));
                    }
                }

            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Error loading the Settings", e);
                setDefaultSettings();
            }
        } else {
            setDefaultSettings();
        }
    }

    private static void setDefaultSettings() {
        volume = 1f;
        drawFPS = false;
        drawCoords = true;
        zoomPercent = 1f;
        outlineText = true;
        fullscreen = false;
        loadingAnimation = true;
        drawChunkBorders = false;
        headlessServerName = "";
        saveSettings();
    }

    public static void saveSettings() {
        try {
            Files.createDirectories(SETTINGS_PATH.getParent());

            JSONObject json = new JSONObject();
            json.put("volume", volume);
            json.put("drawFPS", drawFPS);
            json.put("drawCoords", drawCoords);
            json.put("fullscreen", fullscreen);
            json.put("zoomPercent", zoomPercent);
            json.put("currentSkin", currentSkin);
            json.put("outlineText", outlineText);
            json.put("loadingAnimation", loadingAnimation);
            json.put("drawChunkBorders", drawChunkBorders);

            json.put("recentProjects", recentProjects);

            if (!headlessServerName.isEmpty()) {
                json.put("headlessServerName", headlessServerName);
            }

            try (FileWriter file = new FileWriter(SETTINGS_PATH.toFile())) {
                file.write(json.toString(4));
            }

        } catch (IOException e) {
            Logger.getGlobal().log(Level.WARNING, "Error saving the Settings", e);
        }
    }

    public static float getVolume() {
        return volume;
    }

    public static boolean drawCoords() {
        return drawCoords;
    }

    public static boolean shouldDrawFPS() {
        return drawFPS;
    }

    public static boolean outlineText() {
        return outlineText;
    }

    public static boolean isFullscreen() {
        return fullscreen;
    }

    public static String getCurrentSkin() {
        return currentSkin;
    }

    public static boolean isDirectTargeting() {
        return directTargeting;
    }

    public static void setDrawCoords(boolean value) {
        drawCoords = value;
    }

    public static void setOutlineText(boolean value) {
        outlineText = value;
    }

    public static String getHeadlessServerName() {
        return headlessServerName;
    }

    public static boolean shouldDrawChunkBorders() {
        return drawChunkBorders;
    }

    public static boolean shouldShowLoadingAnimation() {
        return loadingAnimation;
    }

    public static void setShouldDrawFPS(boolean shouldDrawFPS) {
        drawFPS = shouldDrawFPS;
    }

    public static void setCurrentSkin(String skinName) {
        currentSkin = skinName;
        Settings.saveSettings();
    }

    public static void setVolume(float volume) {
        Settings.volume = volume;
    }

    public static float getZoomPercent() {
        return Math.clamp(zoomPercent, 0.25f, 1f);
    }

    public static void setZoomPercent(float zoomPercent) {
        Settings.zoomPercent = zoomPercent;
    }

    public static boolean isExtraDebugStuffEnabled() {
        return extraDebugStuff;
    }

    public static void toggleDirectTargeting() {
        directTargeting = !directTargeting;
    }

    public static void setDrawChunkBorders(boolean shouldDraw) {
        drawChunkBorders = shouldDraw;
    }

    public static void shouldFullscreen(boolean shouldFullscreen) {
        fullscreen = shouldFullscreen;
    }

    public static void setExtraDebugStuffEnabled(boolean isEnabled) {
        extraDebugStuff = isEnabled;
    }

    public static void setShouldShowLoadingAnimation(boolean shouldShowLoadingAnimation) {
        loadingAnimation = shouldShowLoadingAnimation;
    }

    public static void setHeadlessServerName(String newHeadlessServerName) {
        headlessServerName = newHeadlessServerName;
    }

    public static List<String> getRecentProjects() { return new ArrayList<>(recentProjects); }

    public static void addRecentProject(String path) {
        recentProjects.remove(path);
        recentProjects.addFirst(path);
        if (recentProjects.size() > MAX_RECENT_PROJECTS) {
            recentProjects = recentProjects.subList(0, MAX_RECENT_PROJECTS);
        }

        Settings.saveSettings();
    }
}