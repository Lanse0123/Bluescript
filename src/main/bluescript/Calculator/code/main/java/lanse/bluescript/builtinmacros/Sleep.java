package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;

public class Sleep extends BuiltinMacro {
    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        try {
            long value = Long.parseLong(callNode.children().get(1).value());
            try {
                Thread.sleep(value);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e){
            throw BlueScriptInterpreter.error("sleep() milliseconds requires a numeric time but got " + callNode.children().get(1).value(), callNode);
        }
        return null;
    }
}
