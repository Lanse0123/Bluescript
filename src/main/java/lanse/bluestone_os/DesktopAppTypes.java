package lanse.bluestone_os;

import lanse.bex.BexTheRunner;
import lanse.bluestone_os.components.DesktopComponent;
import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.components.views.ImageView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public enum DesktopAppTypes {
    BUILT_IN,
    FOLDER,
    BLUESCRIPT,
    BLUESCRIPT_EXECUTABLE,
    PICTURE,
    VIDEO,
    AUDIO,
    OTHER;

    //TODO - run file
    // If it's internal name ends in bs, have the BlueScript interpreter run that file where the base is
    // somewhere in %appdata% for the bluestoneOS
    // Otherwise if it is a picture, open the picture in a new WindowComponent
    // Otherwise figure it out idk

    public static void getAction(DesktopComponent component){
        switch (component.type){
            case BUILT_IN -> DefaultDesktopAppLoader.runBuiltInFile(component);

            case FOLDER -> {
//                Storage.open(component.address.toUri());
                WindowComponent window = new WindowComponent(300, 300, 0, 0, "idk", BluestoneOS.getDesktopPanel());
                BluestoneOS.getDesktopPanel().addComponent(window);
                //TODO - open folder as an internal popup
            }

            case BLUESCRIPT_EXECUTABLE -> BexTheRunner.run(component.address, false);

            case BLUESCRIPT -> {
                //TODO - run bs file

            }
            case PICTURE -> {
                try {
                    BufferedImage image = ImageIO.read(component.address.toFile());
                    ImageView view = new ImageView(image);
                    WindowComponent window = new WindowComponent(750, 500, 0, 0, "idk", BluestoneOS.getDesktopPanel());
                    window.setView(view);
                    BluestoneOS.getDesktopPanel().addComponent(window);
                } catch (IOException e) {
                    Logger.getGlobal().log(Level.WARNING, "Error reading image from " + component.address);
                }
            }
            case VIDEO -> {
                //TODO - open internal popup with this video (DEAR GOD NOT JAVAFX)
            }
            case AUDIO -> {
                //TODO - check if it is an mp3 or ogg, and play it. Make a small internal popup somewhere to stop it
                // incase it is a really long song or something
            }
            case OTHER -> {
                //TODO - idk go figure it out or something
            }
        }
    }

    public static DesktopAppTypes getType(Path path) {
        if (path == null){
            return BUILT_IN;
        }

        if (Files.isDirectory(path)) {
            return DesktopAppTypes.FOLDER;
        }

        String fileName = path.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".bex")){
            return DesktopAppTypes.BLUESCRIPT_EXECUTABLE;
        }

        if (fileName.endsWith(".bs")) {
            return DesktopAppTypes.BLUESCRIPT;
        }

        if (fileName.endsWith(".png") || fileName.endsWith(".jpg")) {
            return DesktopAppTypes.PICTURE;
        }

        if (fileName.endsWith(".mp4")) {
            return DesktopAppTypes.VIDEO;
        }

        if (fileName.endsWith(".mp3") || fileName.endsWith(".ogg")) {
            return DesktopAppTypes.AUDIO;
        }

        return DesktopAppTypes.OTHER;
    }
}
