package lanse;

import dev.dirs.ProjectDirectories;

import java.net.URI;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Storage {

    public static final ProjectDirectories projectDirectories = ProjectDirectories.from("dev", "Lanse", "BlueScript");

    public static final Path DATA_DIR = Path.of(projectDirectories.dataDir);

    public static final Path CONFIG_DIR = Path.of(projectDirectories.configDir);

    public static final Path DESKTOP_DIR = CONFIG_DIR.resolve("desktop");

    public static void init(){
        //loading class because of the paths, this saves from lag somehow
    }

    public static void open(URI url) {
        try {
            if (!Path.of(url).toRealPath().startsWith(DESKTOP_DIR)) {
                Logger.getGlobal().log(Level.INFO, "Failed to open link going outside of desktop: " + url);
                return;
            }
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(url);
            } else {
                // fallback for some linux environments
                Runtime.getRuntime().exec(new String[] { "xdg-open", url.toString() });
            }
        } catch (Exception ex) {
            Logger.getGlobal().log(Level.WARNING, "Unable to open link: " + url, ex);
        }
    }
}
