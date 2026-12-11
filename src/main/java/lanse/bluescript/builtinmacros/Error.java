package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;

public class Error extends BuiltinMacro {
    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        //TODO - this shouldn't be a runtime exception like the others, it should be its own Exception e
        throw BlueScriptInterpreter.error(callNode.value(), callNode);
    }
}
