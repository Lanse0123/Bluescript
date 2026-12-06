package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;

public class Debug extends BuiltinMacro {
    @Override
    public Object execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        Object result = null;
        for (int i = 1; i < callNode.children().size(); i++) {
            //TODO: print this in a nicer format so it's better for debugging
            BlueScriptParser.Node node = callNode.children().get(i);
            result = interpreter.evaluate(node, argumentContext);
            System.out.println(node + ": " + result);
        }
        return result;
    }
}
