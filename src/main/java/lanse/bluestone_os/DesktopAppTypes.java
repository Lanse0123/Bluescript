package lanse.bluestone_os;

import lanse.bluescript.Main;

import java.util.Optional;

public enum DesktopAppTypes {
    BUILT_IN,
    BLUESCRIPT,
    PICTURE,
    VIDEO,
    OTHER;

    public static Runnable getAction(DesktopAppTypes type, String name){
        if (type == BUILT_IN){
            return switch (name){
                case "BS Editor" -> () -> Main.blueScriptEditor.openEditor(BluestoneOS.getFrame(), Optional.of(Main.interpreter.getProgramPath(Main.scriptID)), false);
                case null, default -> null;
            };
        }

        return null;
    }
}
