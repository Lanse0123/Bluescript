package lanse.bluescript;

import lanse.Storage;
import lanse.bluescript.builtinmacros.BuiltinMacro;
import lanse.bluescript.editor.BlueScriptEditor;
import lanse.bluescript.security.c.h.e.c.k.SecurityCheck;
import lanse.bluestone_os.BluestoneOS;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static final String scriptID = "newTest";

    public static BlueScriptEditor blueScriptEditor = new BlueScriptEditor();
    public static BlueProgramInterpreter interpreter = new BlueProgramInterpreter("Main");
    public static List<BlueProgramInterpreter> bexInterpreters = new ArrayList<>();

    public static void main(String[] args) {
        doGlobalInitializations();

        SecurityCheck.securityCheck("security check");

        Storage.init();

        interpreter.addPackageRoots(List.of(Path.of("src/main/bluescript")));

//        blueScriptEditor.openEditor(null, Optional.of(Main.interpreter.getProgramPath(Main.scriptID)), false);
        BluestoneOS.start();

        bexInterpreters.add(interpreter);
    }

    private static void doGlobalInitializations() {
        BuiltinMacro.initMacroMap();
    }
}
