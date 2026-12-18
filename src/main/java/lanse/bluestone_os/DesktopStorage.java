package lanse.bluestone_os;

import lanse.Storage;
import lanse.bluestone_os.components.DesktopComponent;
import lanse.bluestone_os.components.InteractableComponent;
import lanse.bluestone_os.utils.TextureKey;
import org.json.JSONArray;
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
public class DesktopStorage {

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

                shouldDesktopAppsSnap = json.optBoolean("shouldAppSnap", true);

                //TODO - Load desktopImagePath

            } catch (Exception e) {
                Logger.getGlobal().log(Level.WARNING, "Error loading the Desktop", e);
                setDefaultDesktop();
            }
        } else {
            setDefaultDesktop();
        }
    }

    public static boolean loadDesktopApps(DesktopPanel desktopPanel) {
        boolean hasLoadedAnything = false;

        if (Files.exists(DESKTOP_PATH)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(DESKTOP_PATH.toFile()))) {

                StringBuilder jsonContent = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    jsonContent.append(line);
                }

                JSONObject json = new JSONObject(jsonContent.toString());

                JSONArray components = json.optJSONArray("components");

                if (components != null) {

                    for (int i = 0; i < components.length(); i++) {
                        JSONObject compJson = components.getJSONObject(i);

                        String storedPath = compJson.getString("targetPath");

                        Path targetPath = null;

                        if (!storedPath.equals("null")) {
                            targetPath = Storage.DESKTOP_DIR.resolve(storedPath).normalize();

                            // Make sure the path stays inside the desktop directory.
                            if (!targetPath.startsWith(Storage.DESKTOP_DIR.normalize()) || !Files.exists(targetPath)) {
                                continue;
                            }
                        }

                        String name = targetPath == null ? compJson.getString("name") : targetPath.getFileName().toString();

                        DesktopAppType type = DesktopAppType.getType(targetPath);

                        int x = compJson.getInt("x");
                        int y = compJson.getInt("y");

                        desktopPanel.addComponent(new DesktopComponent(name, x, y, type, desktopPanel, targetPath));

                        hasLoadedAnything = true;
                    }
                }
            } catch (Exception e) {
                Logger.getGlobal().log(Level.WARNING, "Error loading the Desktop Apps", e);
                setDefaultDesktop();
            }
        } else {
            setDefaultDesktop();
        }

        return hasLoadedAnything;
    }

    private static void setDefaultDesktop() {
        saveDesktop(null);
    }

    public static void saveDesktop(DesktopPanel desktopPanel) {
        try {
            Files.createDirectories(DESKTOP_PATH.getParent());

            JSONObject json = new JSONObject();
            JSONArray components = new JSONArray();

            if (desktopPanel != null) {
                for (InteractableComponent component : desktopPanel.getComps()) {
                    if (component instanceof DesktopComponent desktopComponent) {
                        JSONObject compJson = new JSONObject();

                        Path componentPath = desktopComponent.getTargetPath();

                        String targetPath = componentPath == null ? "null" : Storage.DESKTOP_DIR.relativize(componentPath.normalize()).toString().replace('\\', '/');

                        compJson.put("targetPath", targetPath);
                        compJson.put("name", desktopComponent.name);
                        compJson.put("x", desktopComponent.x);
                        compJson.put("y", desktopComponent.y);

                        components.put(compJson);
                    }
                }
            }

            json.put("components", components);
            json.put("shouldAppSnap", shouldDesktopAppsSnap);

            //TODO - save the background image path

            try (FileWriter file = new FileWriter(DESKTOP_PATH.toFile())) {
                file.write(json.toString(4));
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

//        int backgroundNumber = (int) (Math.random() * 5) + 1;

//        return TextureKey.getCopyOfTexture("images/backgrounds/" + backgroundNumber + ".png");
        return TextureKey.getCopyOfTexture("images/backgrounds/BluestoneBackground.png");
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