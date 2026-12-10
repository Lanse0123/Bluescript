package lanse.bluescript;

import lanse.Storage;
import lanse.bluescript.builtinmacros.BuiltinMacro;
import lanse.bluescript.editor.BlueScriptEditor;
import lanse.bluescript.security.c.h.e.c.k.SecurityCheck;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class Main {

    private static final String scriptID = "newTest";

    public static BlueScriptEditor blueScriptEditor;

    public static void main(String[] args) {
        doGlobalInitializations();

        SecurityCheck.securityCheck("security check");

        Storage.init();

        BlueProgramInterpreter interpreter = new BlueProgramInterpreter();
        interpreter.addPackageRoots(List.of(Path.of("src/main/bluescript")));
//        interpreter.run(scriptID);

        //TODO - it doesnt open the file from this call, you need to click another then click original to open it
        blueScriptEditor = new BlueScriptEditor();
        blueScriptEditor.openEditor(Optional.empty(), Optional.of(interpreter.getProgramPath(scriptID)), false);
    }

    private static void doGlobalInitializations() {
        BuiltinMacro.initMacroMap();
    }
}
