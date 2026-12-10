package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;

import java.util.Locale;

public class Uppercase extends BuiltinMacro {
    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        if (callNode.children().size() != 2) {
            throw BlueScriptInterpreter.error("uppercase requires one argument", callNode);
        }

        String value = String.valueOf(interpreter.evaluate(callNode.children().get(1), argumentContext));

        return interpreter.builtinCreator().builtinString(value.toUpperCase(Locale.ROOT));
    }
}
