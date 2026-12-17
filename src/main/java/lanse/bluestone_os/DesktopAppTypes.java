package lanse.bluestone_os;

import lanse.FilenameUtils;
import lanse.bex.BexTheRunner;
import lanse.bluestone_os.components.DesktopComponent;
import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.components.views.AudioView;
import lanse.bluestone_os.components.views.ImageView;
import lanse.bluestone_os.sound.SoundManager;

import javax.imageio.ImageIO;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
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
                Clip clip = SoundManager.getClip(component.address);
                AudioView view = new AudioView(clip);
                WindowComponent window = new WindowComponent(750, 200, 0, 0, "idk", BluestoneOS.getDesktopPanel());
                window.setView(view);
                BluestoneOS.getDesktopPanel().addComponent(window);
                clip.addLineListener(l -> {
                    if (l.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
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

        String extension = FilenameUtils.extension(path).toLowerCase();
        return switch (extension) {
            case "bex" -> DesktopAppTypes.BLUESCRIPT_EXECUTABLE;
            case "bs" -> DesktopAppTypes.BLUESCRIPT;
            case "png", "jpg" -> DesktopAppTypes.PICTURE;
            case "mp4" -> DesktopAppTypes.VIDEO;
            //TODO: mp3, m4a...
            case "ogg", "wav" -> DesktopAppTypes.AUDIO;
            default -> DesktopAppTypes.OTHER;
        };
    }
}
