package lanse.bluestone_os;

import lanse.FilenameUtils;
import lanse.bex.BexTheRunner;
import lanse.bluestone_os.components.DesktopComponent;
import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.components.views.*;
import lanse.bluestone_os.sound.Audio;
import lanse.bluestone_os.sound.SoundManager;
import lanse.bluestone_os.utils.TextureKey;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public enum DesktopAppType {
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
                FolderView view = new FolderView(component.address, window);
                window.setView(view);
                BluestoneOS.getDesktopPanel().addComponent(window);
            }

            case BLUESCRIPT_EXECUTABLE -> BexTheRunner.run(component.address, false);

            case BLUESCRIPT -> {
                showErrorWindow("Bluescript files cannot be run from the desktop for now.");
                //TODO - run bs file

            }
            case PICTURE -> {
                try {
                    BufferedImage image = ImageIO.read(component.address.toFile());
                    WindowComponent window = new WindowComponent(750, 500, 0, 0, "idk", BluestoneOS.getDesktopPanel());
                    ImageView view = new ImageView(image, window);
                    window.setView(view);
                    BluestoneOS.getDesktopPanel().addComponent(window);
                } catch (IOException e) {
                    Logger.getGlobal().log(Level.WARNING, "Error reading image from " + component.address);
                }
            }
            case VIDEO -> {
                showErrorWindow("Videos are unsupported for now.");
                //TODO - open internal popup with this video (DEAR GOD NOT JAVAFX)
            }
            case AUDIO -> {
                WindowComponent window = new WindowComponent(750, 200, 0, 0, "idk", BluestoneOS.getDesktopPanel());
                AbstractView view;
                try {
                    Audio audio = SoundManager.getClip(component.address);
                    view = new AudioView(audio, window);
                    audio.start();
                } catch (Exception e) {
                    view = new ErrorView(e, window);
                }
                window.setView(view);
                BluestoneOS.getDesktopPanel().addComponent(window);
            }
            case OTHER -> {
                showErrorWindow("Unknown filetype '" + FilenameUtils.extension(component.address) + "'");
            }
        }
    }

    private static void showErrorWindow(String message) {
        WindowComponent window = new WindowComponent(750, 200, 0, 0, "idk", BluestoneOS.getDesktopPanel());
        ErrorView view = new ErrorView(new Exception(message), window);
        window.setView(view);
        BluestoneOS.getDesktopPanel().addComponent(window);
    }


    public static DesktopAppType getType(Path path) {
        if (path == null){
            return BUILT_IN;
        }

        if (Files.isDirectory(path)) {
            return DesktopAppType.FOLDER;
        }

        String extension = FilenameUtils.extension(path).toLowerCase();
        return switch (extension) {
            case "bex" -> DesktopAppType.BLUESCRIPT_EXECUTABLE;
            case "bs" -> DesktopAppType.BLUESCRIPT;
            case "png", "jpg" -> DesktopAppType.PICTURE;
            case "mp4", "mov" -> DesktopAppType.VIDEO;
            case "ogg", "wav", "mp3", "m4a" -> DesktopAppType.AUDIO;
            default -> DesktopAppType.OTHER;
        };
    }

    public BufferedImage getIcon(String name, Path address) {
        return switch (this) {
            case BUILT_IN -> TextureKey.getTexture(DefaultDesktopAppLoader.getBuiltInIconString(name));
            case FOLDER -> TextureKey.getTexture("images/assets/folder.png");
            case BLUESCRIPT -> TextureKey.getTexture("Bluescript Icon 3.png");
            case BLUESCRIPT_EXECUTABLE -> TextureKey.getTexture("ByteScript icon 2.png");
            case PICTURE -> {
                try {
                    yield ImageIO.read(address.toFile());
                } catch (IOException e) {
                    yield TextureKey.getTexture("invalid.png");
                }
            }
            case AUDIO -> TextureKey.getTexture("audio.png");
            //TODO - better fallback
            default -> TextureKey.getTexture("unknown.png");
        };
    }
}
