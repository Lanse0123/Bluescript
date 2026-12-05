package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;

public class Print extends BuiltinMacro {
    @Override
    public Object execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        for (int i = 1; i < callNode.children().size(); i++) {
            System.out.println(interpreter.evaluate(callNode.children().get(i), argumentContext));
        }
        return null;
    }
}
