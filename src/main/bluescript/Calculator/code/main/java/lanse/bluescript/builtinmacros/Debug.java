package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;

public class Debug extends BuiltinMacro {
    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        BlueObject result = null;
        for (int i = 1; i < callNode.children().size(); i++) {
            //TODO: print this in a nicer format so it's better for debugging
            BlueScriptParser.Node node = callNode.children().get(i);
            result = interpreter.evaluate(node, argumentContext);
            System.out.println(node + ": " + result);
        }
        return result;
    }
}
