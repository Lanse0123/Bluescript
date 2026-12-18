package lanse.bluestone_os;

import lanse.Storage;
import lanse.bluescript.editor.AirportTerminal;
import lanse.bluescript.editor.BlueScriptEditor;
import lanse.bluestone_os.components.DesktopComponent;
import lanse.bluestone_os.components.views.TaskOverseerView;
import lanse.bluestone_os.components.views.TomeView;

import java.io.IOException;
import java.nio.file.Files;

import static lanse.bluestone_os.DesktopAppType.BUILT_IN;
import static lanse.bluestone_os.DesktopAppType.FOLDER;

public class DefaultDesktopAppLoader {

    //TODO - we should not allow the user to rename built in files that run java code
    public static void loadApps(DesktopPanel parent){
        if (DesktopStorage.loadDesktopApps(parent)) return;

        //TODO - open trash
        parent.addComponent(new DesktopComponent("Trash", 50, 10, BUILT_IN, parent, null));

        //TODO - should open a window that brings you to a Sentient Popcorn Kernel
        parent.addComponent(new DesktopComponent("Kernel", 50, 80, BUILT_IN, parent, null));

        //TODO - parent should be this desktopPanel
        parent.addComponent(new DesktopComponent("BS Editor", 50, 150, BUILT_IN, parent, null));

        //TODO - open Notepad but its like an old scroll / tome
        parent.addComponent(new DesktopComponent("Tome", 50, 220, BUILT_IN, parent, null));

        //TODO - idk
        parent.addComponent(new DesktopComponent("Paint", 50, 290, BUILT_IN, parent, null));

        //TODO - this will be similar to flame graph, but stronger. It will be able to end BlueScript Interpreters
        parent.addComponent(new DesktopComponent("Task Overseer", 50, 360, BUILT_IN, parent, null));

        //TODO - open built in Airport Terminal
        parent.addComponent(new DesktopComponent("Airport Terminal", 50, 430, BUILT_IN, parent, null));

        //TODO - open bonknet
        parent.addComponent(new DesktopComponent("Bonknet", 50, 500, BUILT_IN, parent, null));

        //TODO - make this in BlueScript (it should NOT be BUILT_IN)
        parent.addComponent(new DesktopComponent("Calculator", 50, 570, BUILT_IN, parent, null));

        //TODO - Copy Snipping tool
        parent.addComponent(new DesktopComponent("Picture Tool", 50, 630, BUILT_IN, parent, null));

        //TODO - make games in blueScript
        // Also this needs to be a FOLDER type going to ClassicGames folder or something
        parent.addComponent(new DesktopComponent("Classic Games", 50, 700, FOLDER, parent, Storage.DESKTOP_DIR.resolve("Classic Games")));
        try {
            Files.createDirectories(Storage.DESKTOP_DIR.resolve("Classic Games"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        //TODO - load user apps

        //TODO - load all positions the apps were moved to by the user
    }

    public static void runBuiltInFile(DesktopComponent component){
        DesktopAppType type = component.type;

        if (type == BUILT_IN){
            String name = component.name;
            switch (name){
                case "Trash" -> {}
                case "Kernel" -> {}
                case "BS Editor" -> BlueScriptEditor.openNewEditorFromBluestoneOS();
                case "Tome" -> TomeView.openNewWindowFromBluestoneOS();
                case "Paint" -> {}
                case "Task Overseer" -> TaskOverseerView.openNewWindowFromBluestoneOS();
                case "Airport Terminal" -> AirportTerminal.openNewAirportTerminalFromBluestoneOS();
                case "Bonknet" -> {}
                case "Picture Tool" -> {}
                case null, default -> {}
            }
        }
    }

    public static String getBuiltInIconString(String name){
        return switch (name){
            case "Trash" -> "trash.png";
            case "Kernel" -> "kernel.png";
            case "BS Editor" -> "BluescriptIDE.png";
            case "Tome" -> "tome.png";
            case "Paint" -> "paint.png";
            case "Task Overseer" -> "TaskOverseer.png";
            case "Airport Terminal" -> "AirportTerminal.png";
            case "Bonknet" -> "Bonknet.png";
            case "Picture Tool" -> "camera.png";
            //TODO: better fallback
            case null, default -> "unknown.png";
        };
    }
}
