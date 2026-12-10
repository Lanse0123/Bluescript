package lanse.bluestone_os;

import lanse.Storage;
import lanse.bluestone_os.utils.TextureKey;
import org.json.JSONObject;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse
 * <br><br>
 * This class is responsible for saving and loading the Settings of BluestoneOS to the config directory. **/
public class BlueDesktop {

    private static final Path DESKTOP_PATH = Path.of(Storage.projectDirectories.configDir, "desktop.json");

    private static Path desktopImagePath; //TODO - save and load a desktop image path so you can set your own background
    private static boolean shouldDesktopAppsSnap;

    public static void loadDesktop() {
        if (Files.exists(DESKTOP_PATH)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(DESKTOP_PATH.toFile()))) {

                StringBuilder jsonContent = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    jsonContent.append(line);
                }

                JSONObject json = new JSONObject(jsonContent.toString());
//                volume = json.optFloat("volume", 1f);
//                drawFPS = json.optBoolean("drawFPS", false);
//                headlessServerName = json.optString("headlessServerName");
//                zoomPercent = json.optFloat("zoomPercent", 1f);
//                drawCoords = json.optBoolean("drawCoords", true);
//                currentSkin = json.optString("currentSkin", null);
//                outlineText = json.optBoolean("outlineText", true);
//                drawChunkBorders = json.optBoolean("drawChunkBorders", false);
//                fullscreen = json.optBoolean("fullscreen", false);
//                loadingAnimation = json.optBoolean("loadingAnimation", true);
                shouldDesktopAppsSnap = json.optBoolean("shouldAppSnap", true);
                //TODO - load desktopImagePath
                // load the app array

            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Error loading the Desktop", e);
                setDefaultDesktop();
            }
        } else {
            setDefaultDesktop();
        }
    }

    private static void setDefaultDesktop() {
        saveDesktop();
    }

    public static void saveDesktop() {
        try {
            Files.createDirectories(DESKTOP_PATH.getParent());

            JSONObject settingsJson = new JSONObject();
//            settingsJson.put("volume", volume);
//            settingsJson.put("drawFPS", drawFPS);
//            settingsJson.put("drawCoords", drawCoords);
//            settingsJson.put("fullscreen", fullscreen);
//            settingsJson.put("zoomPercent", zoomPercent);
//            settingsJson.put("currentSkin", currentSkin);
//            settingsJson.put("outlineText", outlineText);
//            settingsJson.put("loadingAnimation", loadingAnimation);
//            settingsJson.put("drawChunkBorders", drawChunkBorders);
//
//            if (!headlessServerName.isEmpty()) {
//                settingsJson.put("headlessServerName", headlessServerName);
//            }
            settingsJson.put("shouldAppSnap", shouldDesktopAppsSnap);
            //TODO - save the background image path
            // For each app on the desktop, save it's name and position

            try (FileWriter file = new FileWriter(DESKTOP_PATH.toFile())) {
                file.write(settingsJson.toString(4));
            }

        } catch (IOException e) {
            Logger.getGlobal().log(Level.WARNING, "Error saving the Settings", e);
        }
    }

    public static BufferedImage getDesktopBackgroundImage() {
        if (desktopImagePath != null && Files.exists(desktopImagePath)) {
            try {
                BufferedImage image = ImageIO.read(desktopImagePath.toFile());

                if (image != null) {
                    return image;
                }
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Error loading desktop background", e);
            }
        }

        int backgroundNumber = (int) (Math.random() * 5) + 1;

        return TextureKey.getCopyOfTexture("images/backgrounds/" + backgroundNumber + ".png");
    }

    public static void setDesktopPath(Path newPath){
        desktopImagePath = newPath;
    }

    public static boolean shouldDesktopAppsSnap(){
        return shouldDesktopAppsSnap;
    }

    public static void setShouldDesktopAppsSnap(boolean newSnapper){
        shouldDesktopAppsSnap = newSnapper;
    }
}